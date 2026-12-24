package com.tomato.tomato_live.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequest(

        @NotNull
        Long menuItemId,

        @NotNull
        @Min(1)
        Integer quantity

) {}