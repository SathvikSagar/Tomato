
package com.tomato.tomato_live.auth.service;

import org.springframework.http.HttpStatus;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.tomato_live.auth.dto.RestaurantRegistrationRequest;
import com.tomato.tomato_live.auth.dto.RestaurantRegistrationResponse;
import com.tomato.tomato_live.restaurant.entity.Restaurant;
import com.tomato.tomato_live.restaurant.repository.RestaurantRepository;
import com.tomato.tomato_live.user.entity.User;
import com.tomato.tomato_live.user.enums.AccountStatus;
import com.tomato.tomato_live.user.enums.UserRole;
import com.tomato.tomato_live.user.repository.UserRepository;

@Service
public class RestaurantRegistrationService {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final PasswordEncoder passwordEncoder;

    public RestaurantRegistrationService(
            UserRepository userRepository,
            RestaurantRepository restaurantRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RestaurantRegistrationResponse registerRestaurant(
            RestaurantRegistrationRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered");
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole(UserRole.RESTAURANT);
        user.setAccountStatus(AccountStatus.PENDING_VERIFICATION);
        user.setActive(true);

        User savedUser = userRepository.save(user);

        Restaurant restaurant = new Restaurant();

        restaurant.setUser(savedUser);
        restaurant.setName(request.getRestaurantName());
        restaurant.setLatitude(request.getLatitude());
        restaurant.setLongitude(request.getLongitude());
        restaurant.setActive(false);

        Restaurant savedRestaurant =
                restaurantRepository.save(restaurant);

        return new RestaurantRegistrationResponse(
                savedUser.getId(),
                savedRestaurant.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedRestaurant.getName(),
                savedUser.getRole().name(),
                savedUser.getAccountStatus().name(),
                "Restaurant registered successfully. Awaiting admin approval.");
    }
}
