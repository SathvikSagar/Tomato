package com.tomato.tomato_live.dispatch.event;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.tomato.tomato_live.dispatch.service.DispatchService;

@Component
public class OrderReadyEventListener {

    private final DispatchService dispatchService;

    public OrderReadyEventListener(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderReady(OrderReadyEvent event) {
        dispatchService.startDispatch(
            event.orderId(),
            event.latitude(),
            event.longitude()
        );
    }
}