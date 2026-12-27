
package com.tomato.tomato_live.menu.controller;

import org.springframework.http.HttpStatus;
import java.util.List;
import com.tomato.tomato_live.menu.dto.MenuItemResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.tomato.tomato_live.menu.dto.MenuItemRequest;
import com.tomato.tomato_live.menu.entity.MenuItem;
import com.tomato.tomato_live.menu.service.MenuItemService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/menu")
public class MenuItemController {

    private final MenuItemService menuItemService;

    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    @PostMapping
    public ResponseEntity<MenuItem> addMenuItem(
            @PathVariable Long restaurantId,
            @Valid @RequestBody MenuItemRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(menuItemService.addMenuItem(restaurantId, request));
    }
    @GetMapping
    public List<MenuItemResponse> getMenuItems(
            @PathVariable Long restaurantId) {

        return menuItemService.getAvailableMenuItems(restaurantId);
    }
}
