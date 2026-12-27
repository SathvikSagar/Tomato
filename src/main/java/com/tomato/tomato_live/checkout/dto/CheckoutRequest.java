package com.tomato.tomato_live.checkout.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CheckoutRequest(

    @NotBlank
    @Size(max = 500)
    String deliveryAddress,

    @NotNull
    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    Double deliveryLatitude,

    @NotNull
    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    Double deliveryLongitude

) {}