
package com.tomato.tomato_live.restaurant.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.tomato.tomato_live.auth.security.CustomUserDetails;
import com.tomato.tomato_live.restaurant.dto.RestaurantOrderResponse;
import com.tomato.tomato_live.restaurant.service.RestaurantOrderService;

@RestController
@RequestMapping("/api/restaurant/orders")
public class RestaurantOrderController {

    private final RestaurantOrderService restaurantOrderService;

    public RestaurantOrderController(
            RestaurantOrderService restaurantOrderService) {
        this.restaurantOrderService = restaurantOrderService;
    }

    @GetMapping
    public List<RestaurantOrderResponse> getOrders(
            Authentication authentication) {

        CustomUserDetails principal =
                (CustomUserDetails) authentication.getPrincipal();

        return restaurantOrderService.getOrders(principal);
    }
}
