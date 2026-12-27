
package com.tomato.tomato_live.order.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tomato.tomato_live.order.entity.OrderStatusHistory;

public interface OrderStatusHistoryRepository
        extends JpaRepository<OrderStatusHistory, Long> {

    List<OrderStatusHistory> findByOrder_IdOrderByChangedAtAsc(Long orderId);
}
