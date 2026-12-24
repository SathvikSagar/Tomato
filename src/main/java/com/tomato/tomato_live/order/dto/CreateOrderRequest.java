package com.tomato.tomato_live.order.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record CreateOrderRequest(

        @NotNull
        Long restaurantId,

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
        Double deliveryLongitude,

        @NotEmpty
        List<@Valid OrderItemRequest> items

) {}