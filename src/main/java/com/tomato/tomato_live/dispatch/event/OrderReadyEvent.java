package com.tomato.tomato_live.dispatch.event;

public record OrderReadyEvent(
    Long orderId,
    Double latitude,
    Double longitude
) {}