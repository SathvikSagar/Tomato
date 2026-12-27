package com.tomato.tomato_live.dispatch.service;

import java.time.OffsetDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.tomato_live.dispatch.entity.RiderAssignment;
import com.tomato.tomato_live.dispatch.enums.AssignmentStatus;
import com.tomato.tomato_live.dispatch.repository.RiderAssignmentRepository;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.entity.OrderStatusHistory;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.order.repository.OrderRepository;
import com.tomato.tomato_live.order.repository.OrderStatusHistoryRepository;
import com.tomato.tomato_live.rider.repository.RiderRepository;
import com.tomato.tomato_live.tracking.dto.TrackingUpdateResponse;
import com.tomato.tomato_live.tracking.service.TrackingService;

@Service
public class RiderDeliveryService {

    private final OrderRepository orderRepository;
    private final RiderRepository riderRepository;
    private final RiderAssignmentRepository assignmentRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final TrackingService trackingService;

    public RiderDeliveryService(
            OrderRepository orderRepository,
            RiderRepository riderRepository,
            RiderAssignmentRepository assignmentRepository,
            OrderStatusHistoryRepository historyRepository,
            TrackingService trackingService) {

        this.orderRepository = orderRepository;
        this.riderRepository = riderRepository;
        this.assignmentRepository = assignmentRepository;
        this.historyRepository = historyRepository;
        this.trackingService = trackingService;
    }

    @Transactional
    public TrackingUpdateResponse pickup(
            Long riderId, Long orderId, Long authenticatedUserId) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        RiderAssignment assignment = getActiveAssignment(orderId);

        validateRider(assignment, riderId, authenticatedUserId);

        if (order.getStatus() != OrderStatus.READY) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only READY orders can be picked up");
        }

        OrderStatus oldStatus = order.getStatus();
        OffsetDateTime now = OffsetDateTime.now();

        order.setStatus(OrderStatus.PICKED_UP);
        orderRepository.save(order);

        recordHistory(
                order, oldStatus, OrderStatus.PICKED_UP,
                authenticatedUserId, "Rider picked up the order", now);

        TrackingUpdateResponse response = new TrackingUpdateResponse(
                orderId, riderId, null, null,
                OrderStatus.PICKED_UP.name(), null, now);

        broadcastAfterCommit(orderId, response);

        return response;
    }

    @Transactional
    public TrackingUpdateResponse deliver(
            Long riderId, Long orderId, Long authenticatedUserId) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        RiderAssignment assignment = getActiveAssignment(orderId);

        validateRider(assignment, riderId, authenticatedUserId);

        if (order.getStatus() != OrderStatus.PICKED_UP) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only PICKED_UP orders can be delivered");
        }

        OrderStatus oldStatus = order.getStatus();
        OffsetDateTime now = OffsetDateTime.now();

        order.setStatus(OrderStatus.DELIVERED);
        orderRepository.save(order);

        assignment.setStatus(AssignmentStatus.COMPLETED);
        assignment.setCompletedAt(now);
        assignmentRepository.save(assignment);

        recordHistory(
                order, oldStatus, OrderStatus.DELIVERED,
                authenticatedUserId, "Rider delivered the order", now);

        TrackingUpdateResponse response = new TrackingUpdateResponse(
                orderId, riderId, null, null,
                OrderStatus.DELIVERED.name(), null, now);

        broadcastAfterCommit(orderId, response);

        return response;
    }

    private RiderAssignment getActiveAssignment(Long orderId) {
        return assignmentRepository.findActiveAssignmentForUpdate(
                orderId, AssignmentStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "No active rider assignment found"));
    }

    private void validateRider(
            RiderAssignment assignment,
            Long riderId,
            Long authenticatedUserId) {

        if (!assignment.getRider().getId().equals(riderId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This order is assigned to another rider");
        }

        var rider = riderRepository.findById(riderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Rider not found"));

        if (!rider.getUser().getId().equals(authenticatedUserId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot update another rider's order");
        }
    }

    private void recordHistory(
            Order order,
            OrderStatus oldStatus,
            OrderStatus newStatus,
            Long changedBy,
            String reason,
            OffsetDateTime now) {

        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(order);
        history.setOldStatus(oldStatus.name());
        history.setNewStatus(newStatus.name());
        history.setChangedBy(changedBy);
        history.setReason(reason);
        history.setChangedAt(now);

        historyRepository.save(history);
    }

    private void broadcastAfterCommit(
            Long orderId, TrackingUpdateResponse response) {

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        trackingService.broadcast(orderId, response);
                    }
                });
    }
}