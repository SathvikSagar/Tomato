
package com.tomato.tomato_live.auth.dto;

public class RestaurantRegistrationResponse {

    private Long userId;
    private Long restaurantId;
    private String ownerName;
    private String email;
    private String restaurantName;
    private String role;
    private String accountStatus;
    private String message;

    public RestaurantRegistrationResponse(
            Long userId,
            Long restaurantId,
            String ownerName,
            String email,
            String restaurantName,
            String role,
            String accountStatus,
            String message) {

        this.userId = userId;
        this.restaurantId = restaurantId;
        this.ownerName = ownerName;
        this.email = email;
        this.restaurantName = restaurantName;
        this.role = role;
        this.accountStatus = accountStatus;
        this.message = message;
    }

    public Long getUserId() { return userId; }
    public Long getRestaurantId() { return restaurantId; }
    public String getOwnerName() { return ownerName; }
    public String getEmail() { return email; }
    public String getRestaurantName() { return restaurantName; }
    public String getRole() { return role; }
    public String getAccountStatus() { return accountStatus; }
    public String getMessage() { return message; }
}
