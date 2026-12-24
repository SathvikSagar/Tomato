package com.tomato.tomato_live.order.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.tomato.tomato_live.order.enums.OrderStatus;

public record CreateOrderResponse(
        Long orderId,
        OrderStatus status,
        BigDecimal total,
        OffsetDateTime createdAt
) {}