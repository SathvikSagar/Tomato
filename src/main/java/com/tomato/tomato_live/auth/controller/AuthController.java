
package com.tomato.tomato_live.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.tomato.tomato_live.auth.dto.CustomerRegistrationRequest;
import com.tomato.tomato_live.auth.dto.CustomerRegistrationResponse;
import com.tomato.tomato_live.auth.dto.RiderRegistrationRequest;
import com.tomato.tomato_live.auth.dto.RiderRegistrationResponse;
import com.tomato.tomato_live.auth.dto.RestaurantRegistrationRequest;
import com.tomato.tomato_live.auth.dto.RestaurantRegistrationResponse;
import com.tomato.tomato_live.auth.dto.LoginRequest;
import com.tomato.tomato_live.auth.dto.LoginResponse;

import com.tomato.tomato_live.auth.service.CustomerRegistrationService;
import com.tomato.tomato_live.auth.service.RiderRegistrationService;
import com.tomato.tomato_live.auth.service.RestaurantRegistrationService;
import com.tomato.tomato_live.auth.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final CustomerRegistrationService customerRegistrationService;
    private final RiderRegistrationService riderRegistrationService;
    private final RestaurantRegistrationService restaurantRegistrationService;
    private final AuthService authService;

    public AuthController(
            CustomerRegistrationService customerRegistrationService,
            RiderRegistrationService riderRegistrationService,
            RestaurantRegistrationService restaurantRegistrationService,
            AuthService authService) {

        this.customerRegistrationService = customerRegistrationService;
        this.riderRegistrationService = riderRegistrationService;
        this.restaurantRegistrationService = restaurantRegistrationService;
        this.authService = authService;
    }

    @PostMapping("/register/customer")
    public ResponseEntity<CustomerRegistrationResponse> registerCustomer(
            @Valid @RequestBody CustomerRegistrationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerRegistrationService.registerCustomer(request));
    }

    @PostMapping("/register/rider")
    public ResponseEntity<RiderRegistrationResponse> registerRider(
            @Valid @RequestBody RiderRegistrationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(riderRegistrationService.registerRider(request));
    }

    @PostMapping("/register/restaurant")
    public ResponseEntity<RestaurantRegistrationResponse> registerRestaurant(
            @Valid @RequestBody RestaurantRegistrationRequest request) {

        System.out.println("RESTAURANT REGISTRATION ENDPOINT HIT");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(restaurantRegistrationService.registerRestaurant(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }
}
