package com.tomato.tomato_live.dispatch.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.tomato.tomato_live.auth.security.CustomUserDetails;
import com.tomato.tomato_live.dispatch.service.RiderDeliveryService;
import com.tomato.tomato_live.tracking.dto.TrackingUpdateResponse;

@RestController
@RequestMapping("/api/riders")
public class RiderDeliveryController {

    private final RiderDeliveryService deliveryService;

    public RiderDeliveryController(
            RiderDeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @PostMapping("/{id}/orders/{orderId}/pickup")
    public ResponseEntity<TrackingUpdateResponse> pickup(
            @PathVariable Long id,
            @PathVariable Long orderId,
            Authentication authentication) {

        CustomUserDetails principal =
                (CustomUserDetails) authentication.getPrincipal();

        TrackingUpdateResponse response = deliveryService.pickup(
                id,
                orderId,
                principal.getUser().getId()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/orders/{orderId}/deliver")
    public ResponseEntity<TrackingUpdateResponse> deliver(
            @PathVariable Long id,
            @PathVariable Long orderId,
            Authentication authentication) {

        CustomUserDetails principal =
                (CustomUserDetails) authentication.getPrincipal();

        TrackingUpdateResponse response = deliveryService.deliver(
                id,
                orderId,
                principal.getUser().getId()
        );

        return ResponseEntity.ok(response);
    }
}