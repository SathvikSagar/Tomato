package com.tomato.tomato_live.admin.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.admin.dto.PendingApprovalResponse;
import com.tomato.tomato_live.restaurant.entity.Restaurant;
import com.tomato.tomato_live.restaurant.repository.RestaurantRepository;
import com.tomato.tomato_live.rider.entity.Rider;
import com.tomato.tomato_live.rider.repository.RiderRepository;
import com.tomato.tomato_live.user.entity.User;
import com.tomato.tomato_live.user.enums.AccountStatus;
import com.tomato.tomato_live.user.enums.UserRole;
import com.tomato.tomato_live.user.repository.UserRepository;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final RiderRepository riderRepository;
    private final RestaurantRepository restaurantRepository;

    public AdminService(
            UserRepository userRepository,
            RiderRepository riderRepository,
            RestaurantRepository restaurantRepository) {
        this.userRepository = userRepository;
        this.riderRepository = riderRepository;
        this.restaurantRepository = restaurantRepository;
    }

    @Transactional(readOnly = true)
    public List<PendingApprovalResponse> getPendingApprovals() {

        return userRepository
                .findByAccountStatus(AccountStatus.PENDING_VERIFICATION)
                .stream()
                .filter(user -> user.getRole() == UserRole.RIDER
                        || user.getRole() == UserRole.RESTAURANT)
                .map(user -> new PendingApprovalResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getPhone(),
                        user.getRole()
                ))
                .toList();
    }
    @Transactional
    public void approveUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getAccountStatus() != AccountStatus.PENDING_VERIFICATION) {
            throw new RuntimeException("User is not pending approval");
        }

        if (user.getRole() == UserRole.RIDER) {
            Rider rider = riderRepository.findByUserId(userId)
                    .orElseThrow(() -> new RuntimeException("Rider profile not found"));

            rider.setAvailable(true);

        } else if (user.getRole() == UserRole.RESTAURANT) {
            Restaurant restaurant = restaurantRepository.findByUserId(userId)
                    .orElseThrow(() -> new RuntimeException("Restaurant profile not found"));

            restaurant.setActive(true);

        } else {
            throw new RuntimeException("Only riders and restaurants can be approved");
        }

        user.setAccountStatus(AccountStatus.ACTIVE);
    }

    @Transactional
    public void rejectUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getAccountStatus() != AccountStatus.PENDING_VERIFICATION) {
            throw new RuntimeException("User is not pending approval");
        }

        if (user.getRole() != UserRole.RIDER
                && user.getRole() != UserRole.RESTAURANT) {
            throw new RuntimeException("Only riders and restaurants can be rejected");
        }

        user.setAccountStatus(AccountStatus.REJECTED);
    }
}