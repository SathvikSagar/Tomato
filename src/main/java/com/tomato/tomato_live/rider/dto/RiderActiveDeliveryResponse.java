package com.tomato.tomato_live.rider.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record RiderActiveDeliveryResponse(
        Long orderId,
        String orderStatus,
        String deliveryAddress,
        BigDecimal total,
        OffsetDateTime assignedAt,
        Double deliveryLatitude,
        Double deliveryLongitude
) {}