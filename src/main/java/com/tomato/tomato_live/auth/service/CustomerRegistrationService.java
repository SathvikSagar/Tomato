
package com.tomato.tomato_live.auth.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.tomato_live.auth.dto.CustomerRegistrationRequest;
import com.tomato.tomato_live.auth.dto.CustomerRegistrationResponse;
import com.tomato.tomato_live.customer.entity.Customer;
import com.tomato.tomato_live.customer.repository.CustomerRepository;
import com.tomato.tomato_live.user.entity.User;
import com.tomato.tomato_live.user.enums.AccountStatus;
import com.tomato.tomato_live.user.enums.UserRole;
import com.tomato.tomato_live.user.repository.UserRepository;

@Service
public class CustomerRegistrationService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerRegistrationService(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CustomerRegistrationResponse registerCustomer(
            CustomerRegistrationRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );
        user.setPhone(request.getPhone());
        user.setRole(UserRole.CUSTOMER);
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setActive(true);

        User savedUser = userRepository.save(user);

        Customer customer = new Customer();
        customer.setUser(savedUser);
        customer.setPhone(request.getPhone());

        Customer savedCustomer = customerRepository.save(customer);

        return new CustomerRegistrationResponse(
                savedUser.getId(),
                savedCustomer.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole().name(),
                savedUser.getAccountStatus().name(),
                "Customer registered successfully"
        );
    }
}
