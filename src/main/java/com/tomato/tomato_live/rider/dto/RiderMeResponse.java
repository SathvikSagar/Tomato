package com.tomato.tomato_live.rider.dto;

public record RiderMeResponse(
    Long riderId,
    Long userId,
    Integer capacity,
    Boolean available
) {}