
package com.tomato.tomato_live.cart.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.tomato.tomato_live.cart.dto.AddCartItemRequest;
import com.tomato.tomato_live.cart.dto.CartResponse;
import com.tomato.tomato_live.cart.service.CartService;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Get customer's cart
    @GetMapping
    public CartResponse getCart() {
        return cartService.getCart();
    }

    // Add item to cart
    @PostMapping("/items")
    @ResponseStatus(HttpStatus.OK)
    public CartResponse addItem(
            @Valid @RequestBody AddCartItemRequest request) {

        return cartService.addItem(
            request.menuItemId(),
            request.quantity()
        );
    }

    // Update item quantity
    @PutMapping("/items/{menuItemId}")
    public CartResponse updateQuantity(
            @PathVariable Long menuItemId,
            @Valid @RequestBody AddCartItemRequest request) {

        return cartService.updateQuantity(
            menuItemId,
            request.quantity()
        );
    }

    // Remove item
    @DeleteMapping("/items/{menuItemId}")
    public CartResponse removeItem(
            @PathVariable Long menuItemId) {

        return cartService.removeItem(menuItemId);
    }

    // Clear cart
    @DeleteMapping
    public CartResponse clearCart() {
        return cartService.clearCart();
    }
}
