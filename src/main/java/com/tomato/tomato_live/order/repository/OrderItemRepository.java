package com.tomato.tomato_live.order.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tomato.tomato_live.order.entity.OrderItem;

public interface OrderItemRepository
        extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderId(Long orderId);
}