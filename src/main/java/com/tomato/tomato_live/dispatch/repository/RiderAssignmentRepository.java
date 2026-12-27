
package com.tomato.tomato_live.dispatch.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.tomato.tomato_live.dispatch.entity.RiderAssignment;
import com.tomato.tomato_live.dispatch.enums.AssignmentStatus;

import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface RiderAssignmentRepository
        extends JpaRepository<RiderAssignment, Long> {

    List<RiderAssignment> findByRider_IdAndStatus(
            Long riderId,
            AssignmentStatus status
    );

    boolean existsByOrder_IdAndStatus(
            Long orderId,
            AssignmentStatus status
    );

    long countByRider_IdAndStatus(
            Long riderId,
            AssignmentStatus status
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT a FROM RiderAssignment a
        WHERE a.order.id = :orderId
        AND a.status = :status
    """)
    Optional<RiderAssignment> findActiveAssignmentForUpdate(
            @Param("orderId") Long orderId,
            @Param("status") AssignmentStatus status
    );
}
