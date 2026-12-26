package com.tomato.tomato_live.payment.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PaymentWebhookRequest(
    @NotBlank String id,
    @NotBlank String type,
    @NotNull @Valid PaymentWebhookData data
) {}