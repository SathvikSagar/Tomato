
package com.tomato.tomato_live.cart.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;

import com.tomato.tomato_live.cart.dto.CartItemResponse;
import com.tomato.tomato_live.cart.dto.CartResponse;
import com.tomato.tomato_live.auth.security.CustomUserDetails;
import com.tomato.tomato_live.cart.entity.Cart;
import com.tomato.tomato_live.cart.entity.CartItem;
import com.tomato.tomato_live.cart.repository.CartItemRepository;
import com.tomato.tomato_live.cart.repository.CartRepository;
import com.tomato.tomato_live.customer.entity.Customer;
import com.tomato.tomato_live.customer.repository.CustomerRepository;
import com.tomato.tomato_live.menu.entity.MenuItem;
import com.tomato.tomato_live.menu.repository.MenuItemRepository;
import com.tomato.tomato_live.user.entity.User;
import com.tomato.tomato_live.user.enums.UserRole;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CustomerRepository customerRepository;
    private final MenuItemRepository menuItemRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            CustomerRepository customerRepository,
            MenuItemRepository menuItemRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.customerRepository = customerRepository;
        this.menuItemRepository = menuItemRepository;
    }

    // Get authenticated customer
    private Customer getAuthenticatedCustomer() {

        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        if (!(principal instanceof CustomUserDetails userDetails)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        User user = userDetails.getUser();

        if (user.getRole() != UserRole.CUSTOMER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can access carts"
            );
        }

        return customerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer profile not found"
                ));
    }

    // Get existing cart or create a new one
    private Cart getOrCreateCart(Customer customer) {

        return cartRepository.findByCustomerId(customer.getId())
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setCustomer(customer);
                    return cartRepository.save(cart);
                });
    }

    // Get customer's cart
    @Transactional
    public CartResponse getCart() {
        Customer customer = getAuthenticatedCustomer();
        Cart cart = getOrCreateCart(customer);
        return toResponse(cart);
    }

    // Add item to cart
    @Transactional
    public CartResponse addItem(Long menuItemId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero"
            );
        }

        Customer customer = getAuthenticatedCustomer();
        Cart cart = getOrCreateCart(customer);

        MenuItem menuItem = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Menu item not found"
                ));

        if (!Boolean.TRUE.equals(menuItem.getAvailable())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Menu item is unavailable"
            );
        }

        CartItem existingItem = cartItemRepository
                .findByCartIdAndMenuItemId(cart.getId(), menuItemId)
                .orElse(null);

        if (existingItem != null) {

            existingItem.setQuantity(
                    existingItem.getQuantity() + quantity
            );

        } else {

            CartItem newItem = new CartItem();
            newItem.setMenuItem(menuItem);
            newItem.setQuantity(quantity);

            cart.addItem(newItem);
            cartItemRepository.save(newItem);
        }

        return toResponse(cart);
    }

    // Update item quantity
    @Transactional
    public CartResponse updateQuantity(Long menuItemId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero"
            );
        }

        Customer customer = getAuthenticatedCustomer();
        Cart cart = getOrCreateCart(customer);

        CartItem item = cartItemRepository
                .findByCartIdAndMenuItemId(cart.getId(), menuItemId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart item not found"
                ));

        item.setQuantity(quantity);

        return toResponse(cart);
    }

    // Remove item from cart
    @Transactional
    public CartResponse removeItem(Long menuItemId) {

        Customer customer = getAuthenticatedCustomer();
        Cart cart = getOrCreateCart(customer);

        CartItem item = cartItemRepository
                .findByCartIdAndMenuItemId(cart.getId(), menuItemId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart item not found"
                ));

        cart.removeItem(item);
        return toResponse(cart);
    }

    // Clear entire cart
    @Transactional
    public CartResponse clearCart(){

        Customer customer = getAuthenticatedCustomer();
        Cart cart = getOrCreateCart(customer);

        cart.getItems().clear();
        return toResponse(cart);
    }
    private CartResponse toResponse(Cart cart) {

        List<CartItemResponse> items = cart.getItems()
            .stream()
            .map(item -> {
                var menuItem = item.getMenuItem();
                var restaurant = menuItem.getRestaurant();

                BigDecimal subtotal = menuItem.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

                return new CartItemResponse(
                    item.getId(),
                    menuItem.getId(),
                    menuItem.getName(),
                    menuItem.getPrice(),
                    item.getQuantity(),
                    subtotal,
                    restaurant.getId(),
                    restaurant.getName()
                );
            })
            .toList();

        int totalItems = items.stream()
            .mapToInt(CartItemResponse::quantity)
            .sum();

        BigDecimal totalAmount = items.stream()
            .map(CartItemResponse::subtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(
            cart.getId(),
            items,
            totalItems,
            totalAmount
        );
    }
}
