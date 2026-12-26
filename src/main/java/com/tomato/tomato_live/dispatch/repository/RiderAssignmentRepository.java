package com.tomato.tomato_live.dispatch.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.tomato.tomato_live.dispatch.entity.RiderAssignment;
import com.tomato.tomato_live.dispatch.enums.AssignmentStatus;

public interface RiderAssignmentRepository extends JpaRepository<RiderAssignment, Long> {

    List<RiderAssignment> findByRiderIdAndStatus(
            Long riderId, AssignmentStatus status);

    boolean existsByOrderIdAndStatus(
            Long orderId, AssignmentStatus status);

    long countByRiderIdAndStatus(
            Long riderId, AssignmentStatus status);
}