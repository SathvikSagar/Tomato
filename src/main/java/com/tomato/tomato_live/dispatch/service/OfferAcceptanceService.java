package com.tomato.tomato_live.dispatch.service;

import java.time.OffsetDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.tomato_live.dispatch.dto.OfferAcceptanceResponse;
import com.tomato.tomato_live.dispatch.entity.RiderAssignment;
import com.tomato.tomato_live.dispatch.enums.AssignmentStatus;
import com.tomato.tomato_live.dispatch.enums.OfferStatus;
import com.tomato.tomato_live.dispatch.repository.RiderAssignmentRepository;
import com.tomato.tomato_live.dispatch.repository.RiderOfferRepository;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.order.repository.OrderRepository;
import com.tomato.tomato_live.rider.repository.RiderRepository;

@Service
public class OfferAcceptanceService {

    private final OrderRepository orderRepository;
    private final RiderRepository riderRepository;
    private final RiderOfferRepository offerRepository;
    private final RiderAssignmentRepository assignmentRepository;

    public OfferAcceptanceService(
            OrderRepository orderRepository,
            RiderRepository riderRepository,
            RiderOfferRepository offerRepository,
            RiderAssignmentRepository assignmentRepository) {

        this.orderRepository = orderRepository;
        this.riderRepository = riderRepository;
        this.offerRepository = offerRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Transactional
    public OfferAcceptanceResponse acceptOffer(
            Long riderId, Long offerId, Long authenticatedUserId) {

        // 1. Lock the offer briefly to identify its order.
        var initialOffer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Offer not found"));

        Long orderId = initialOffer.getOrder().getId();

        // 2. Always lock the order first.
        var order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        // 3. Lock the rider to protect capacity.
        var rider = riderRepository.findByIdForUpdate(riderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Rider not found"));

        if (!rider.getUser().getId().equals(authenticatedUserId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You cannot accept another rider's offer");
        }

        // 4. Lock and re-read the offer.
        var offer = offerRepository.findByIdForUpdate(offerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Offer not found"));

        if (!offer.getRider().getId().equals(riderId)
                || !offer.getOrder().getId().equals(orderId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Offer does not belong to this rider");
        }

        // 5. Validate offer.
        if (offer.getStatus() != OfferStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Offer is no longer pending");
        }

        if (!offer.getExpiresAt().isAfter(OffsetDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Offer has expired");
        }

        // 6. Validate order and rider.
        if (order.getStatus() != OrderStatus.READY) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Order is not ready for dispatch");
        }

        if (!Boolean.TRUE.equals(rider.getAvailable())
                || !Boolean.TRUE.equals(rider.getUser().getActive())
                || rider.getUser().getAccountStatus() == null
                || !rider.getUser().getAccountStatus().name().equals("ACTIVE")) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Rider is not available");
        }

        if (rider.getLastSeenAt() == null
                || rider.getLastSeenAt().isBefore(
                        OffsetDateTime.now().minusSeconds(60))) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Rider is offline");
        }

        // 7. Check if the order already has an active assignment.
        if (assignmentRepository.existsByOrder_IdAndStatus(
                orderId, AssignmentStatus.ACTIVE)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Order already assigned");
        }

        // 8. Enforce rider capacity.
        long activeAssignments =
                assignmentRepository.countByRider_IdAndStatus(
                        riderId, AssignmentStatus.ACTIVE);

        if (activeAssignments >= rider.getCapacity()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Rider capacity reached");
        }

        // 9. Create assignment.
        RiderAssignment assignment = new RiderAssignment();
        assignment.setOrder(order);
        assignment.setRider(rider);
        assignment.setStatus(AssignmentStatus.ACTIVE);

        assignmentRepository.save(assignment);

        // 10. Accept the offer.
        offer.setStatus(OfferStatus.ACCEPTED);
        offer.setRespondedAt(OffsetDateTime.now());
        offerRepository.save(offer);

        return new OfferAcceptanceResponse(
                orderId,
                riderId,
                "ACTIVE",
                "Order successfully assigned to rider"
        );
    }
}