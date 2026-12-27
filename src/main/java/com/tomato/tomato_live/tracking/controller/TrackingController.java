package com.tomato.tomato_live.tracking.controller;

import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.tomato.tomato_live.auth.security.CustomUserDetails;
import com.tomato.tomato_live.tracking.service.TrackingService;
import com.tomato.tomato_live.order.repository.OrderRepository;
import com.tomato.tomato_live.user.entity.User;

@RestController
@RequestMapping("/api/orders")
public class TrackingController {

    private final TrackingService trackingService;
    private final OrderRepository orderRepository;

    public TrackingController(
            TrackingService trackingService,
            OrderRepository orderRepository) {
        this.trackingService = trackingService;
        this.orderRepository = orderRepository;
    }

    @GetMapping(value = "/{id}/track",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter trackOrder(
            @PathVariable Long id,
            Authentication authentication) {

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        User user = userDetails.getUser();

        var order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (!order.getCustomer().getUser().getId()
                .equals(user.getId())) {
            throw new RuntimeException(
                    "You are not authorized to track this order");
        }

        return trackingService.subscribe(id);
    }
}