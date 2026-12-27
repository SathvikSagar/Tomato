package com.tomato.tomato_live.rider.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.tomato.tomato_live.auth.security.CustomUserDetails;
import com.tomato.tomato_live.rider.dto.RiderMeResponse;
import com.tomato.tomato_live.rider.entity.Rider;
import com.tomato.tomato_live.rider.repository.RiderRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/riders")
public class RiderMeController {

    private final RiderRepository riderRepository;

    public RiderMeController(RiderRepository riderRepository) {
        this.riderRepository = riderRepository;
    }

    @GetMapping("/me")
    public RiderMeResponse getMyRider(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Rider rider = riderRepository.findByUserId(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Rider profile not found"));

        return new RiderMeResponse(
                rider.getId(),
                userDetails.getId(),
                rider.getCapacity(),
                rider.getAvailable()
        );
    }
}