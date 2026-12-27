
package com.tomato.tomato_live.restaurant.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record RestaurantOrderResponse(
        Long orderId,
        String status,
        BigDecimal total,
        String deliveryAddress,
        OffsetDateTime createdAt,
        List<RestaurantOrderItemResponse> items
) {}
