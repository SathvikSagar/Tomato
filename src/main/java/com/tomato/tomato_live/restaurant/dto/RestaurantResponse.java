package com.tomato.tomato_live.restaurant.dto;

public record RestaurantResponse(
        Long id,
        String name,
        Double latitude,
        Double longitude
) {}