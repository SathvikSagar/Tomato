
package com.tomato.tomato_live.dispatch.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.tomato.tomato_live.dispatch.enums.AssignmentStatus;
import com.tomato.tomato_live.dispatch.repository.RiderAssignmentRepository;
import com.tomato.tomato_live.dispatch.service.DispatchService;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.order.repository.OrderRepository;

@Component
public class DispatchRetryScheduler {

    private final OrderRepository orderRepository;
    private final DispatchService dispatchService;

    public DispatchRetryScheduler(
            OrderRepository orderRepository,
            DispatchService dispatchService) {
        this.orderRepository = orderRepository;
        this.dispatchService = dispatchService;
    }

    @Scheduled(fixedDelay = 10000)
    public void retryDispatch() {

        orderRepository.findReadyOrdersWithoutActiveAssignment(
                OrderStatus.READY,
                AssignmentStatus.ACTIVE
        ).forEach(order ->
                dispatchService.startDispatch(
                        order.getId(),
                        order.getDeliveryLatitude(),
                        order.getDeliveryLongitude()
                )
        );
    }
}
