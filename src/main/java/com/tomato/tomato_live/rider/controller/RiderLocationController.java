package com.tomato.tomato_live.rider.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.tomato.tomato_live.auth.security.CustomUserDetails;
import com.tomato.tomato_live.rider.dto.RiderLocationRequest;
import com.tomato.tomato_live.rider.repository.RiderRepository;
import com.tomato.tomato_live.rider.service.RiderLocationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/riders")
public class RiderLocationController {

    private final RiderLocationService locationService;
    private final RiderRepository riderRepository;

    public RiderLocationController(
            RiderLocationService locationService,
            RiderRepository riderRepository) {
        this.locationService = locationService;
        this.riderRepository = riderRepository;
    }

    @PostMapping("/{id}/location")
    public ResponseEntity<String> updateLocation(
            @PathVariable Long id,
            @Valid @RequestBody RiderLocationRequest request,
            Authentication authentication) {

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        Long authenticatedUserId = userDetails.getUser().getId();

        var rider = riderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rider not found"));

        if (!rider.getUser().getId().equals(authenticatedUserId)) {
            return ResponseEntity.status(403)
                    .body("You cannot update another rider's location");
        }

        locationService.updateLocation(
                id,
                request.latitude(),
                request.longitude()
        );

        return ResponseEntity.ok("Rider location updated successfully");
    }
}