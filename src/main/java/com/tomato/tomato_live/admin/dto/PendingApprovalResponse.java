package com.tomato.tomato_live.admin.dto;

import com.tomato.tomato_live.user.enums.UserRole;

public record PendingApprovalResponse(
        Long userId,
        String name,
        String email,
        String phone,
        UserRole role
) {}