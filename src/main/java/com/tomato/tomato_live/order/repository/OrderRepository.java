package com.tomato.tomato_live.order.repository;

import java.util.List;

import java.util.Optional;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;

import com.tomato.tomato_live.dispatch.enums.AssignmentStatus;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.enums.OrderStatus;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerId(Long customerId);

    List<Order> findByRestaurantId(Long restaurantId);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Order o WHERE o.id = :orderId")
    Optional<Order> findByIdForUpdate(@Param("orderId") Long orderId);
    List<Order> findByStatus(OrderStatus status);
    @Query("""
    	    SELECT o FROM Order o
    	    WHERE o.status = :status
    	    AND NOT EXISTS (
    	        SELECT a.id FROM RiderAssignment a
    	        WHERE a.order.id = o.id
    	        AND a.status = :assignmentStatus
    	    )
    	""")
    	List<Order> findReadyOrdersWithoutActiveAssignment(
    	        @Param("status") OrderStatus status,
    	        @Param("assignmentStatus") AssignmentStatus assignmentStatus
    	);
    Optional<Order> findByIdAndCustomer_User_Id(
            Long orderId,
            Long userId
    );
}