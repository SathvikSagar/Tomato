
package com.tomato.tomato_live.checkout.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.tomato.tomato_live.checkout.dto.CheckoutRequest;
import com.tomato.tomato_live.checkout.dto.CheckoutResponse;
import com.tomato.tomato_live.checkout.service.CheckoutService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping
    public ResponseEntity<CheckoutResponse> checkout(
            @Valid @RequestBody CheckoutRequest request,
            @RequestHeader("Idempotency-Key") String checkoutKey) {

        CheckoutResponse response =
                checkoutService.checkout(request, checkoutKey);

        return ResponseEntity.ok(response);
    }
}
