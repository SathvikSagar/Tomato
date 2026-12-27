package com.tomato.tomato_live.order.controller;

import org.springframework.http.HttpStatus;
import com.tomato.tomato_live.order.dto.OrderTrackingDetailsResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.tomato.tomato_live.order.dto.CreateOrderRequest;
import com.tomato.tomato_live.order.dto.CreateOrderResponse;
import com.tomato.tomato_live.order.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
@Validated
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<CreateOrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey) {

        CreateOrderResponse response =
                orderService.createOrder(request, idempotencyKey);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @PostMapping("/{id}/accept")
    public ResponseEntity<CreateOrderResponse> acceptOrder(
            @PathVariable Long id) {

        return ResponseEntity.ok(orderService.acceptOrder(id));
    }

    @PostMapping("/{id}/ready")
    public ResponseEntity<CreateOrderResponse> markOrderReady(
            @PathVariable Long id) {

        return ResponseEntity.ok(orderService.markOrderReady(id));
    }

	@GetMapping("/{id}/tracking-details")
	public ResponseEntity<OrderTrackingDetailsResponse> getTrackingDetails(
	        @PathVariable Long id) {
	
	    return ResponseEntity.ok(
	            orderService.getTrackingDetails(id)
	    );
	}

}