
package com.tomato.tomato_live.rider.service;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.rider.entity.Rider;
import com.tomato.tomato_live.rider.repository.RiderRepository;
import com.tomato.tomato_live.dispatch.entity.RiderAssignment;
import com.tomato.tomato_live.dispatch.enums.AssignmentStatus;
import com.tomato.tomato_live.dispatch.repository.RiderAssignmentRepository;
import com.tomato.tomato_live.tracking.dto.TrackingUpdateResponse;
import com.tomato.tomato_live.tracking.service.TrackingService;

@Service
public class RiderLocationService {

    private static final String RIDER_GEO_KEY = "riders:locations";

    private static final double AVERAGE_SPEED_KMH = 20.0;
    private static final int ETA_BUFFER_MINUTES = 3;

    private final RedisTemplate<String, String> redisTemplate;
    private final RiderRepository riderRepository;
    private final RiderAssignmentRepository assignmentRepository;
    private final TrackingService trackingService;

    public RiderLocationService(
            RedisTemplate<String, String> redisTemplate,
            RiderRepository riderRepository,
            RiderAssignmentRepository assignmentRepository,
            TrackingService trackingService) {

        this.redisTemplate = redisTemplate;
        this.riderRepository = riderRepository;
        this.assignmentRepository = assignmentRepository;
        this.trackingService = trackingService;
    }

    @Transactional
    public void updateLocation(
            Long riderId,
            Double latitude,
            Double longitude) {

        Rider rider = riderRepository.findById(riderId)
                .orElseThrow(() ->
                        new RuntimeException("Rider not found"));

        if (!Boolean.TRUE.equals(rider.getUser().isActive())
                || rider.getUser().getAccountStatus() == null
                || !rider.getUser().getAccountStatus()
                        .name().equals("ACTIVE")) {

            throw new RuntimeException("Rider account is not active");
        }

        OffsetDateTime now = OffsetDateTime.now();

        // 1. Update Redis GEO
        redisTemplate.opsForGeo().add(
                RIDER_GEO_KEY,
                new Point(longitude, latitude),
                riderId.toString()
        );

        // 2. Update last-seen timestamp
        redisTemplate.opsForValue().set(
                "rider:last_seen:" + riderId,
                now.toString()
        );

        // 3. Update PostgreSQL
        rider.setLastSeenAt(now);
        riderRepository.save(rider);

        // 4. Find all active assignments for this rider
        List<RiderAssignment> assignments =
        		assignmentRepository.findByRider_IdAndStatus(
        			    riderId,
        			    AssignmentStatus.ACTIVE
        			);

        // 5. Broadcast location to each assigned order
        for (RiderAssignment assignment : assignments) {

            var order = assignment.getOrder();

            int eta = calculateEtaMinutes(
                    latitude,
                    longitude,
                    order.getDeliveryLatitude(),
                    order.getDeliveryLongitude()
            );

            TrackingUpdateResponse response =
                    new TrackingUpdateResponse(
                            order.getId(),
                            riderId,
                            latitude,
                            longitude,
                            order.getStatus().name(),
                            eta,
                            now
                    );

            trackingService.broadcast(order.getId(), response);
        }
    }

    private int calculateEtaMinutes(
            double riderLat,
            double riderLon,
            double deliveryLat,
            double deliveryLon) {

        double distanceKm = calculateDistance(
                riderLat,
                riderLon,
                deliveryLat,
                deliveryLon
        );

        double travelMinutes =
                (distanceKm / AVERAGE_SPEED_KMH) * 60;

        return (int) Math.ceil(
                travelMinutes + ETA_BUFFER_MINUTES
        );
    }

    private double calculateDistance(
            double lat1,
            double lon1,
            double lat2,
            double lon2) {

        double earthRadiusKm = 6371.0;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a =
                Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );

        return earthRadiusKm * c;
    }
}
