package com.tomato.tomato_live.payment.controller;

import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.tomato.tomato_live.auth.security.CustomUserDetails;
import com.tomato.tomato_live.payment.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
@Profile("demo")
public class MockPaymentController {

    private final PaymentService paymentService;

    public MockPaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/{orderId}/token")
    public ResponseEntity<Map<String, Object>> generateToken(
            @PathVariable Long orderId,
            Authentication authentication) {

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        return ResponseEntity.ok(
                paymentService.generatePaymentToken(
                        orderId, userDetails.getId()));
    }

    @PostMapping("/{orderId}/mock-success")
    public ResponseEntity<Map<String, Object>> mockPayment(
            @PathVariable Long orderId,
            @RequestHeader("X-Payment-Token") String token,
            Authentication authentication) {

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        return ResponseEntity.ok(
                paymentService.processMockPayment(
                        orderId, userDetails.getId(), token));
    }
}