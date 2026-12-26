package com.tomato.tomato_live.payment.dto;

public record PaymentWebhookResponse(
    String message,
    Long orderId,
    String paymentStatus,
    String orderStatus
) {}