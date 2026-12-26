package com.tomato.tomato_live.payment.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.order.repository.OrderRepository;
import com.tomato.tomato_live.payment.dto.PaymentWebhookRequest;
import com.tomato.tomato_live.payment.dto.PaymentWebhookResponse;
import com.tomato.tomato_live.payment.entity.Payment;
import com.tomato.tomato_live.payment.enums.PaymentStatus;
import com.tomato.tomato_live.payment.repository.PaymentRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentSignatureVerifier signatureVerifier;
    private final ObjectMapper objectMapper;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            PaymentSignatureVerifier signatureVerifier,
            ObjectMapper objectMapper) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.signatureVerifier = signatureVerifier;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public PaymentWebhookResponse processWebhook(
            String signature,
            String rawBody) {

        // 1. Verify webhook signature
        if (!signatureVerifier.isValidSignature(signature, rawBody)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid webhook signature");
        }

        // 2. Parse webhook JSON
        PaymentWebhookRequest request;

        try {
            request = objectMapper.readValue(
                    rawBody, PaymentWebhookRequest.class);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid webhook payload");
        }

        // 3. Validate event type
        if (!"payment.succeeded".equals(request.type())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Unsupported payment event");
        }

        // 4. Check duplicate webhook event
        if (paymentRepository.findByWebhookEventId(request.id()).isPresent()) {
            return new PaymentWebhookResponse(
                    "Webhook already processed",
                    request.data().order_id(),
                    "SUCCEEDED",
                    "PLACED"
            );
        }

        // 5. Lock order to prevent concurrent payment processing
        Order order = orderRepository
                .findByIdForUpdate(request.data().order_id())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        // 6. Find payment
        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"));

        // 7. Validate amount
        BigDecimal webhookAmount = request.data().amount();

        if (webhookAmount == null ||
                payment.getAmount().compareTo(webhookAmount) != 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Payment amount mismatch");
        }

        // 8. Prevent processing an already completed payment
        if (payment.getStatus() == PaymentStatus.SUCCEEDED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Payment already completed");
        }

        if (payment.getStatus() != PaymentStatus.PENDING ||
                order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Invalid payment or order state");
        }

        // 9. Update payment
        payment.setStatus(PaymentStatus.SUCCEEDED);
        payment.setWebhookEventId(request.id());
        payment.setPaidAt(OffsetDateTime.now());

        // 10. Update order
        order.setStatus(OrderStatus.PLACED);

        paymentRepository.save(payment);

        return new PaymentWebhookResponse(
                "Payment successful",
                order.getId(),
                "SUCCEEDED",
                "PLACED"
        );
    }
}