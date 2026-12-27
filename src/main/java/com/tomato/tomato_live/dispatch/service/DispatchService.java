
package com.tomato.tomato_live.dispatch.service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.dispatch.entity.RiderOffer;
import com.tomato.tomato_live.dispatch.enums.OfferStatus;
import com.tomato.tomato_live.dispatch.enums.AssignmentStatus;
import com.tomato.tomato_live.dispatch.repository.RiderOfferRepository;
import com.tomato.tomato_live.dispatch.repository.RiderAssignmentRepository;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.order.repository.OrderRepository;
import com.tomato.tomato_live.rider.entity.Rider;

@Service
public class DispatchService {

    private final OrderRepository orderRepository;
    private final RiderOfferRepository offerRepository;
    private final RiderAssignmentRepository assignmentRepository;
    private final NearbyRiderService nearbyRiderService;

    public DispatchService(
            OrderRepository orderRepository,
            RiderOfferRepository offerRepository,
            RiderAssignmentRepository assignmentRepository,
            NearbyRiderService nearbyRiderService) {

        this.orderRepository = orderRepository;
        this.offerRepository = offerRepository;
        this.assignmentRepository = assignmentRepository;
        this.nearbyRiderService = nearbyRiderService;
    }

    @Transactional
    public void startDispatch(Long orderId, Double latitude, Double longitude) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.READY) {
            return;
        }

        // 1. Stop if a rider is already assigned
        boolean alreadyAssigned =
                assignmentRepository.existsByOrder_IdAndStatus(
                        orderId, AssignmentStatus.ACTIVE);

        if (alreadyAssigned) {
            System.out.println(
                    "Order " + orderId + " already assigned. Skipping dispatch.");
            return;
        }

        OffsetDateTime now = OffsetDateTime.now();

        // 2. Don't create another offer while one is active
        boolean activeOffer =
                offerRepository.existsByOrderIdAndStatusAndExpiresAtAfter(
                        orderId, OfferStatus.PENDING, now);

        if (activeOffer) {
            return;
        }

        // 3. Find nearby available riders
        List<Rider> nearbyRiders =
                nearbyRiderService.findNearbyAvailableRiders(
                        latitude, longitude);

        for (Rider rider : nearbyRiders) {

            Optional<RiderOffer> existing =
                    offerRepository.findByOrderIdAndRiderId(
                            orderId, rider.getId());

            RiderOffer offer;

            if (existing.isPresent()) {

                offer = existing.get();

                if (offer.getStatus() == OfferStatus.ACCEPTED
                        || offer.getStatus() == OfferStatus.REJECTED) {
                    continue;
                }

                offer.setStatus(OfferStatus.PENDING);
                offer.setExpiresAt(now.plusSeconds(30));
                offer.setRespondedAt(null);

            } else {

                offer = new RiderOffer();
                offer.setOrder(order);
                offer.setRider(rider);
                offer.setStatus(OfferStatus.PENDING);
                offer.setExpiresAt(now.plusSeconds(30));
            }

            offerRepository.save(offer);

            System.out.println(
                    "Dispatch offer created/reissued. Order: "
                    + orderId + ", Rider: " + rider.getId());

            return;
        }

        System.out.println("No eligible riders for order: " + orderId);
    }
}
