
package com.tomato.tomato_live.auth.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.tomato_live.auth.dto.RiderRegistrationRequest;
import com.tomato.tomato_live.auth.dto.RiderRegistrationResponse;
import com.tomato.tomato_live.rider.entity.Rider;
import com.tomato.tomato_live.rider.repository.RiderRepository;
import com.tomato.tomato_live.user.entity.User;
import com.tomato.tomato_live.user.enums.AccountStatus;
import com.tomato.tomato_live.user.enums.UserRole;
import com.tomato.tomato_live.user.repository.UserRepository;

@Service
public class RiderRegistrationService {

    private final UserRepository userRepository;
    private final RiderRepository riderRepository;
    private final PasswordEncoder passwordEncoder;

    public RiderRegistrationService(
            UserRepository userRepository,
            RiderRepository riderRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.riderRepository = riderRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RiderRegistrationResponse registerRider(
            RiderRegistrationRequest request) {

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
        user.setRole(UserRole.RIDER);
        user.setAccountStatus(AccountStatus.PENDING_VERIFICATION);
        user.setActive(true);

        User savedUser = userRepository.save(user);

        Rider rider = new Rider();
        rider.setUser(savedUser);
        rider.setCapacity(2);
        rider.setAvailable(false);

        Rider savedRider = riderRepository.save(rider);

        return new RiderRegistrationResponse(
                savedUser.getId(),
                savedRider.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole().name(),
                savedUser.getAccountStatus().name(),
                "Rider registered successfully. Awaiting admin approval.");
    }
}
