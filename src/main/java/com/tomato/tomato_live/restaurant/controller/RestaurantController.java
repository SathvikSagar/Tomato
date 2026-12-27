package com.tomato.tomato_live.restaurant.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.tomato.tomato_live.restaurant.dto.RestaurantResponse;
import com.tomato.tomato_live.restaurant.service.RestaurantService;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public List<RestaurantResponse> getRestaurants() {
        return restaurantService.getActiveRestaurants();
    }

    @GetMapping("/{id}")
    public RestaurantResponse getRestaurant(@PathVariable Long id) {
        return restaurantService.getRestaurant(id);
    }
}