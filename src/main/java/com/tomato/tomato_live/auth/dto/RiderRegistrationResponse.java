
package com.tomato.tomato_live.auth.dto;

public class RiderRegistrationResponse {

    private Long userId;
    private Long riderId;
    private String name;
    private String email;
    private String role;
    private String accountStatus;
    private String message;

    public RiderRegistrationResponse(
            Long userId,
            Long riderId,
            String name,
            String email,
            String role,
            String accountStatus,
            String message) {

        this.userId = userId;
        this.riderId = riderId;
        this.name = name;
        this.email = email;
        this.role = role;
        this.accountStatus = accountStatus;
        this.message = message;
    }

    public Long getUserId() { return userId; }
    public Long getRiderId() { return riderId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getAccountStatus() { return accountStatus; }
    public String getMessage() { return message; }
}
