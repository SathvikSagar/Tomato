
package com.tomato.tomato_live.checkout.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.tomato.tomato_live.auth.security.CustomUserDetails;
import com.tomato.tomato_live.cart.entity.Cart;
import com.tomato.tomato_live.cart.entity.CartItem;
import com.tomato.tomato_live.cart.repository.CartRepository;
import com.tomato.tomato_live.checkout.dto.CheckoutRequest;
import com.tomato.tomato_live.checkout.dto.CheckoutResponse;
import com.tomato.tomato_live.customer.entity.Customer;
import com.tomato.tomato_live.customer.repository.CustomerRepository;
import com.tomato.tomato_live.order.dto.CreateOrderRequest;
import com.tomato.tomato_live.order.dto.CreateOrderResponse;
import com.tomato.tomato_live.order.dto.OrderItemRequest;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.repository.IdempotencyKeyRepository;
import com.tomato.tomato_live.order.service.OrderService;

import jakarta.persistence.EntityNotFoundException;

@Service
public class CheckoutService {

    private final CartRepository cartRepository;
    private final CustomerRepository customerRepository;
    private final OrderService orderService;
    private final IdempotencyKeyRepository idempotencyKeyRepository;

    public CheckoutService(
            CartRepository cartRepository,
            CustomerRepository customerRepository,
            OrderService orderService,
            IdempotencyKeyRepository idempotencyKeyRepository) {

        this.cartRepository = cartRepository;
        this.customerRepository = customerRepository;
        this.orderService = orderService;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
    }

    @Transactional
    public CheckoutResponse checkout(
            CheckoutRequest request,
            String checkoutKey) {

        if (checkoutKey == null || checkoutKey.isBlank()
                || checkoutKey.length() > 180) {
            throw new IllegalArgumentException(
                    "Invalid checkout idempotency key");
        }

        Long userId = getAuthenticatedUserId();
        String prefix = "checkout:" + checkoutKey + ":";

        var existingKeys =
                idempotencyKeyRepository.findCheckoutKeys(userId, prefix);

        // Return previously created orders on retry.
        if (!existingKeys.isEmpty()) {

            List<CreateOrderResponse> existingOrders =
                    existingKeys.stream()
                            .map(key -> {
                                if (key.getOrder() == null) {
                                    throw new IllegalStateException(
                                            "Checkout is incomplete. Please retry.");
                                }
                                return toOrderResponse(key.getOrder());
                            })
                            .toList();

            return new CheckoutResponse(existingOrders);
        }

        Cart cart = getCustomerCart(userId);

        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }

        // Group cart items by restaurant.
        Map<Long, List<CartItem>> itemsByRestaurant =
                cart.getItems().stream()
                        .collect(Collectors.groupingBy(
                                item -> item.getMenuItem()
                                        .getRestaurant().getId()));

        // Create one order for each restaurant.
        List<CreateOrderResponse> orders =
                itemsByRestaurant.entrySet().stream()
                        .map(entry -> {

                            Long restaurantId = entry.getKey();

                            List<OrderItemRequest> items =
                                    entry.getValue().stream()
                                            .map(item -> new OrderItemRequest(
                                                    item.getMenuItem().getId(),
                                                    item.getQuantity()))
                                            .toList();

                            CreateOrderRequest orderRequest =
                                    new CreateOrderRequest(
                                            restaurantId,
                                            request.deliveryAddress(),
                                            request.deliveryLatitude(),
                                            request.deliveryLongitude(),
                                            items);

                            String orderKey =
                                    prefix + "restaurant:" + restaurantId;

                            return orderService.createOrder(
                                    orderRequest, orderKey);
                        })
                        .toList();

        // Clear cart only after all orders succeed.
        cart.getItems().clear();

        return new CheckoutResponse(orders);
    }

    private Long getAuthenticatedUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal()
                        instanceof CustomUserDetails user)) {
            throw new IllegalStateException("User is not authenticated");
        }

        return user.getId();
    }

    private Cart getCustomerCart(Long userId) {

        Customer customer = customerRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Customer not found"));

        return cartRepository.findByCustomerId(customer.getId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Cart not found"));
    }

    private CreateOrderResponse toOrderResponse(Order order) {

        return new CreateOrderResponse(
                order.getId(),
                order.getStatus(),
                order.getTotal(),
                order.getCreatedAt()
        );
    }
}
