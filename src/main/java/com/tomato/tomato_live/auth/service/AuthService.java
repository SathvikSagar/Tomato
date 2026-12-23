
package com.tomato.tomato_live.auth.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.tomato_live.auth.dto.LoginRequest;
import com.tomato.tomato_live.auth.dto.LoginResponse;
import com.tomato.tomato_live.user.entity.User;
import com.tomato.tomato_live.user.enums.AccountStatus;
import com.tomato.tomato_live.user.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"));

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password");
        }

        if (!user.isActive()
                || user.getAccountStatus() == AccountStatus.REJECTED
                || user.getAccountStatus() == AccountStatus.SUSPENDED) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Your account is not permitted to log in");
        }

        String token = jwtService.generateToken(user);

        return new LoginResponse(
                token,
                user.getId(),
                user.getEmail(),
                user.getRole().name(),
                user.getAccountStatus().name());
    }
}
