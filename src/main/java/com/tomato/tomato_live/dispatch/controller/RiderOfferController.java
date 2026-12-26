package com.tomato.tomato_live.dispatch.controller;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.tomato.tomato_live.auth.security.CustomUserDetails;
import com.tomato.tomato_live.dispatch.dto.OfferAcceptanceResponse;
import com.tomato.tomato_live.dispatch.dto.RiderOfferResponse;
import com.tomato.tomato_live.dispatch.enums.OfferStatus;
import com.tomato.tomato_live.dispatch.repository.RiderOfferRepository;
import com.tomato.tomato_live.dispatch.service.OfferAcceptanceService;
import com.tomato.tomato_live.rider.repository.RiderRepository;

@RestController
@RequestMapping("/api/riders")
public class RiderOfferController {
	
	private final OfferAcceptanceService offerAcceptanceService;
    private final RiderRepository riderRepository;
    private final RiderOfferRepository offerRepository;

    public RiderOfferController(
            RiderRepository riderRepository,
            RiderOfferRepository offerRepository,
            OfferAcceptanceService offerAcceptanceService) {
        this.riderRepository = riderRepository;
        this.offerRepository = offerRepository;
        this.offerAcceptanceService = offerAcceptanceService;
        
    }

    @GetMapping("/{id}/offers")
    public ResponseEntity<?> getOffers(
            @PathVariable Long id,
            Authentication authentication) {

        CustomUserDetails principal =
                (CustomUserDetails) authentication.getPrincipal();

        Long userId = principal.getUser().getId();

        var rider = riderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Rider not found"));

        if (!rider.getUser().getId().equals(userId)) {
            return ResponseEntity.status(403)
                    .body("You cannot view another rider's offers");
        }

        List<RiderOfferResponse> offers =
                offerRepository
                        .findByRiderIdAndStatusAndExpiresAtAfter(
                                id,
                                OfferStatus.PENDING,
                                OffsetDateTime.now())
                        .stream()
                        .map(offer -> new RiderOfferResponse(
                                offer.getId(),
                                offer.getOrder().getId()))
                        .toList();

        return ResponseEntity.ok(
                java.util.Map.of("offers", offers));
    }
    @PostMapping("/{id}/offers/{offerId}/accept")
    public ResponseEntity<OfferAcceptanceResponse> acceptOffer(
            @PathVariable Long id,
            @PathVariable Long offerId,
            Authentication authentication) {

        CustomUserDetails principal =
                (CustomUserDetails) authentication.getPrincipal();

        OfferAcceptanceResponse response = offerAcceptanceService.acceptOffer(
                id,
                offerId,
                principal.getUser().getId()
        );

        return ResponseEntity.ok(response);
    }
}