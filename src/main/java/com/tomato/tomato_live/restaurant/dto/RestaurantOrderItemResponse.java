
package com.tomato.tomato_live.restaurant.dto;

import java.math.BigDecimal;

public record RestaurantOrderItemResponse(
        String name,
        Integer quantity,
        BigDecimal price
) {}
