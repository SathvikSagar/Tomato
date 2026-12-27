package com.tomato.tomato_live.rider.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.tomato_live.auth.security.CustomUserDetails;
import com.tomato.tomato_live.dispatch.enums.AssignmentStatus;
import com.tomato.tomato_live.dispatch.repository.RiderAssignmentRepository;
import com.tomato.tomato_live.rider.dto.RiderActiveDeliveryResponse;
import com.tomato.tomato_live.rider.entity.Rider;
import com.tomato.tomato_live.rider.repository.RiderRepository;

@RestController
@RequestMapping("/api/riders")
public class RiderActiveDeliveryController {

    private final RiderRepository riderRepository;
    private final RiderAssignmentRepository assignmentRepository;

    public RiderActiveDeliveryController(
            RiderRepository riderRepository,
            RiderAssignmentRepository assignmentRepository) {
        this.riderRepository = riderRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @GetMapping("/me/active-deliveries")
    public List<RiderActiveDeliveryResponse> getActiveDeliveries(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Rider rider = riderRepository.findByUserId(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Rider not found"));

        return assignmentRepository.findByRider_IdAndStatus(
                rider.getId(), AssignmentStatus.ACTIVE
        ).stream().map(assignment -> {

            var order = assignment.getOrder();

            return new RiderActiveDeliveryResponse(
                    order.getId(),
                    order.getStatus().name(),
                    order.getDeliveryAddress(),
                    order.getTotal(),
                    assignment.getAssignedAt(),
                    order.getDeliveryLatitude(),
                    order.getDeliveryLongitude()
            );

        }).toList();
    }
}