package com.tomato.tomato_live.auth.dto;

public class CustomerRegistrationResponse {

    private Long userId;
    private Long customerId;
    private String name;
    private String email;
    private String role;
    private String accountStatus;
    private String message;

    public CustomerRegistrationResponse(
            Long userId,
            Long customerId,
            String name,
            String email,
            String role,
            String accountStatus,
            String message) {

        this.userId = userId;
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.role = role;
        this.accountStatus = accountStatus;
        this.message = message;
    }

    public Long getUserId() { return userId; }
    public Long getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getAccountStatus() { return accountStatus; }
    public String getMessage() { return message; }
}