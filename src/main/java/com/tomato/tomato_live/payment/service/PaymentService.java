
package com.tomato.tomato_live.payment.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.Instant;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.entity.OrderStatusHistory;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.order.repository.OrderRepository;
import com.tomato.tomato_live.order.repository.OrderStatusHistoryRepository;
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
    private final OrderStatusHistoryRepository historyRepository;
    private final PaymentTokenService paymentTokenService;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            PaymentSignatureVerifier signatureVerifier,
            ObjectMapper objectMapper,
            OrderStatusHistoryRepository historyRepository,
            PaymentTokenService paymentTokenService) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.signatureVerifier = signatureVerifier;
        this.objectMapper = objectMapper;
        this.historyRepository = historyRepository;
        this.paymentTokenService = paymentTokenService;
    }

    // =====================================================
    // REAL WEBHOOK PAYMENT PROCESSING
    // =====================================================

    @Transactional
    public PaymentWebhookResponse processWebhook(
            String signature,
            String rawBody) {

        if (!signatureVerifier.isValidSignature(signature, rawBody)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid webhook signature");
        }

        PaymentWebhookRequest request;

        try {
            request = objectMapper.readValue(
                    rawBody,
                    PaymentWebhookRequest.class);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid webhook payload");
        }

        if (!"payment.succeeded".equals(request.type())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported payment event");
        }

        if (paymentRepository.findByWebhookEventId(request.id()).isPresent()) {
            return new PaymentWebhookResponse(
                    "Webhook already processed",
                    request.data().order_id(),
                    "SUCCEEDED",
                    "PLACED");
        }

        Order order = orderRepository.findByIdForUpdate(
                request.data().order_id())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"));

        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"));

        BigDecimal webhookAmount = request.data().amount();

        if (webhookAmount == null ||
                payment.getAmount().compareTo(webhookAmount) != 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment amount mismatch");
        }

        if (payment.getStatus() == PaymentStatus.SUCCEEDED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Payment already completed");
        }

        if (payment.getStatus() != PaymentStatus.PENDING ||
                order.getStatus() != OrderStatus.PENDING_PAYMENT) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid payment or order state");
        }

        payment.setStatus(PaymentStatus.SUCCEEDED);
        payment.setWebhookEventId(request.id());
        payment.setPaidAt(OffsetDateTime.now());

        paymentRepository.save(payment);

        OrderStatus oldStatus = order.getStatus();

        order.setStatus(OrderStatus.PLACED);

        Order savedOrder = orderRepository.save(order);

        saveOrderHistory(
                savedOrder,
                oldStatus,
                OrderStatus.PLACED,
                "Payment successful");

        return new PaymentWebhookResponse(
                "Payment successful",
                savedOrder.getId(),
                "SUCCEEDED",
                "PLACED");
    }

    // =====================================================
    // GENERATE SIGNED PAYMENT TOKEN
    // =====================================================

    @Transactional
    public Map<String, Object> generatePaymentToken(
            Long orderId,
            Long userId) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"));

        // Verify customer ownership
        if (!order.getCustomer().getUser().getId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot pay for this order");
        }

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order is not awaiting payment");
        }

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Payment is not pending");
        }

        PaymentTokenService.GeneratedToken generated =
                paymentTokenService.generateToken(
                        orderId,
                        userId,
                        payment.getAmount());

        payment.setPaymentTokenId(generated.tokenId());
        payment.setPaymentTokenExpiresAt(generated.expiresAt());
        payment.setPaymentTokenUsed(false);

        paymentRepository.save(payment);

        return Map.of(
                "orderId", orderId,
                "paymentToken", generated.token(),
                "expiresAt", generated.expiresAt(),
                "amount", payment.getAmount(),
                "currency", "INR");
    }

    // =====================================================
    // VERIFY TOKEN AND PROCESS MOCK PAYMENT
    // DEMO ONLY
    // =====================================================

    @Transactional
    public Map<String, Object> processMockPayment(
            Long orderId,
            Long userId,
            String token) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"));

        // Verify customer ownership
        if (!order.getCustomer().getUser().getId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot pay for this order");
        }

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"));

        if (payment.getStatus() != PaymentStatus.PENDING ||
                order.getStatus() != OrderStatus.PENDING_PAYMENT) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid payment state");
        }

        // Verify HMAC signature and expiry
        PaymentTokenService.TokenClaims claims;

        try {
            claims = paymentTokenService.verifyToken(token);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    e.getMessage());
        }

        // Validate token claims against database values
        try {
            BigDecimal tokenAmount = new BigDecimal(claims.amount());

            if (!claims.orderId().equals(orderId)
                    || !claims.customerId().equals(userId)
                    || !"INR".equals(claims.currency())
                    || payment.getAmount().compareTo(tokenAmount) != 0) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Payment token does not match order");
            }

        } catch (NumberFormatException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid payment token amount");
        }

        // Validate stored token ID
        if (payment.isPaymentTokenUsed()
                || payment.getPaymentTokenId() == null
                || !payment.getPaymentTokenId().equals(claims.tokenId())
                || payment.getPaymentTokenExpiresAt() == null
                || !payment.getPaymentTokenExpiresAt().toInstant()
                        .equals(Instant.ofEpochSecond(claims.expiresAt()))
                || !payment.getPaymentTokenExpiresAt().isAfter(
                        OffsetDateTime.now(ZoneOffset.UTC))) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Payment token is invalid, expired or already used");
        }

        // Consume token and complete payment in one transaction
        payment.setPaymentTokenUsed(true);
        payment.setStatus(PaymentStatus.SUCCEEDED);
        payment.setPaidAt(OffsetDateTime.now(ZoneOffset.UTC));

        paymentRepository.save(payment);

        OrderStatus oldStatus = order.getStatus();

        order.setStatus(OrderStatus.PLACED);

        Order savedOrder = orderRepository.save(order);

        saveOrderHistory(
                savedOrder,
                oldStatus,
                OrderStatus.PLACED,
                "Mock payment successful - verified token");

        return Map.of(
                "message", "Mock payment successful",
                "orderId", orderId,
                "paymentStatus", "SUCCEEDED",
                "orderStatus", "PLACED");
    }

    // =====================================================
    // SHARED ORDER HISTORY METHOD
    // =====================================================

    private void saveOrderHistory(
            Order order,
            OrderStatus oldStatus,
            OrderStatus newStatus,
            String reason) {

        OrderStatusHistory history = new OrderStatusHistory();

        history.setOrder(order);
        history.setOldStatus(oldStatus.name());
        history.setNewStatus(newStatus.name());
        history.setChangedBy(null);
        history.setReason(reason);
        history.setChangedAt(OffsetDateTime.now());

        historyRepository.save(history);
    }
}
