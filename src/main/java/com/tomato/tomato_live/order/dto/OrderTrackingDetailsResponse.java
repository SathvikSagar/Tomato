
package com.tomato.tomato_live.order.dto;

public record OrderTrackingDetailsResponse(
        Long orderId,
        String deliveryAddress,
        Double deliveryLatitude,
        Double deliveryLongitude
) {}
