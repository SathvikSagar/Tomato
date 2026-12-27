
package com.tomato.tomato_live.restaurant.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.auth.security.CustomUserDetails;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.entity.OrderItem;
import com.tomato.tomato_live.order.repository.OrderItemRepository;
import com.tomato.tomato_live.order.repository.OrderRepository;
import com.tomato.tomato_live.restaurant.dto.RestaurantOrderItemResponse;
import com.tomato.tomato_live.restaurant.dto.RestaurantOrderResponse;
import com.tomato.tomato_live.restaurant.entity.Restaurant;
import com.tomato.tomato_live.restaurant.repository.RestaurantRepository;

@Service
public class RestaurantOrderService {

    private final RestaurantRepository restaurantRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public RestaurantOrderService(
            RestaurantRepository restaurantRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository) {
        this.restaurantRepository = restaurantRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional(readOnly = true)
    public List<RestaurantOrderResponse> getOrders(
            CustomUserDetails principal) {

        Long userId = principal.getUser().getId();

        Restaurant restaurant = restaurantRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException("Restaurant profile not found"));

        List<Order> orders =
                orderRepository.findByRestaurantId(restaurant.getId());

        return orders.stream()
                .map(this::toResponse)
                .toList();
    }

    private RestaurantOrderResponse toResponse(Order order) {

        List<RestaurantOrderItemResponse> items =
                orderItemRepository.findByOrderId(order.getId())
                        .stream()
                        .map(this::toItemResponse)
                        .toList();

        return new RestaurantOrderResponse(
                order.getId(),
                order.getStatus().name(),
                order.getTotal(),
                order.getDeliveryAddress(),
                order.getCreatedAt(),
                items
        );
    }

    private RestaurantOrderItemResponse toItemResponse(OrderItem item) {
        return new RestaurantOrderItemResponse(
                item.getItemNameSnapshot(),
                item.getQuantity(),
                item.getUnitPriceSnapshot()
        );
    }
}
