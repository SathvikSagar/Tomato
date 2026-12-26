package com.tomato.tomato_live.payment.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record PaymentWebhookData(
    @NotNull Long order_id,
    @NotNull @DecimalMin("0.01") BigDecimal amount
) {}