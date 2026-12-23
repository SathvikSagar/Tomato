
package com.tomato.tomato_live.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.tomato.tomato_live.user.entity.User;
import com.tomato.tomato_live.user.enums.AccountStatus;
import com.tomato.tomato_live.user.enums.UserRole;
import com.tomato.tomato_live.user.repository.UserRepository;

@Configuration
public class AdminBootstrapConfig {

    @Value("${app.admin.name:}")
    private String adminName;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Bean
    public CommandLineRunner createInitialAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // Skip bootstrap if credentials are not configured.
            if (adminName.isBlank()
                    || adminEmail.isBlank()
                    || adminPassword.isBlank()) {

                System.out.println("Admin bootstrap skipped: credentials not configured.");
                return;
            }

            // Don't create duplicate admin accounts.
            if (userRepository.existsByEmail(adminEmail)) {
                User existingUser = userRepository.findByEmail(adminEmail)
                        .orElseThrow();

                if (existingUser.getRole() != UserRole.ADMIN) {
                    throw new IllegalStateException(
                            "Configured admin email belongs to a non-admin user.");
                }

                System.out.println("Admin account already exists.");
                return;
            }

            User admin = new User();

            admin.setName(adminName);
            admin.setEmail(adminEmail);
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setRole(UserRole.ADMIN);
            admin.setAccountStatus(AccountStatus.ACTIVE);
            admin.setActive(true);

            userRepository.save(admin);

            System.out.println("Initial admin account created successfully.");
        };
    }
}
