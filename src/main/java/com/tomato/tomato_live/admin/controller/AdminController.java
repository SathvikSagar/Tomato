package com.tomato.tomato_live.admin.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tomato.tomato_live.admin.dto.PendingApprovalResponse;
import com.tomato.tomato_live.admin.service.AdminService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/approvals/pending")
    public List<PendingApprovalResponse> getPendingApprovals() {
        return adminService.getPendingApprovals();
    }
    
    @PostMapping("/users/{userId}/approve")
    public String approveUser(@PathVariable Long userId) {
        adminService.approveUser(userId);
        return "User approved successfully";
    }

    @PostMapping("/users/{userId}/reject")
    public String rejectUser(@PathVariable Long userId) {
        adminService.rejectUser(userId);
        return "User rejected successfully";
    }
}