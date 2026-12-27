
package com.tomato.tomato_live.support.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.tomato.tomato_live.auth.security.CustomUserDetails;
import com.tomato.tomato_live.support.dto.SupportAskRequest;
import com.tomato.tomato_live.support.dto.SupportAskResponse;
import com.tomato.tomato_live.support.service.SupportService;

@RestController
@RequestMapping("/api/support")
public class SupportController {

    private final SupportService supportService;

    public SupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @PostMapping("/ask")
    public ResponseEntity<SupportAskResponse> askQuestion(
            @Valid @RequestBody SupportAskRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Long userId = userDetails.getUser().getId();

        SupportAskResponse response =
                supportService.askQuestion(request, userId);

        return ResponseEntity.ok(response);
    }
}
