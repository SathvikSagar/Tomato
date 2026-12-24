package com.tomato.tomato_live.order.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tomato.tomato_live.order.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerId(Long customerId);

    List<Order> findByRestaurantId(Long restaurantId);
}