package com.tomato.tomato_live.dispatch.dto;

public record OfferAcceptanceResponse(
        Long orderId,
        Long riderId,
        String assignmentStatus,
        String message
) {}