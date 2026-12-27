package com.tomato.tomato_live.dispatch.service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.tomato.tomato_live.dispatch.enums.AssignmentStatus;
import com.tomato.tomato_live.dispatch.repository.RiderAssignmentRepository;
import com.tomato.tomato_live.rider.entity.Rider;
import com.tomato.tomato_live.rider.repository.RiderRepository;

@Service
public class NearbyRiderService {

    private static final String RIDER_GEO_KEY = "riders:locations";

    private final RedisTemplate<String, String> redisTemplate;
    private final RiderRepository riderRepository;
    private final RiderAssignmentRepository assignmentRepository;

    public NearbyRiderService(
            RedisTemplate<String, String> redisTemplate,
            RiderRepository riderRepository,
            RiderAssignmentRepository assignmentRepository) {

        this.redisTemplate = redisTemplate;
        this.riderRepository = riderRepository;
        this.assignmentRepository = assignmentRepository;
    }

    public List<Rider> findNearbyAvailableRiders(
            Double latitude, Double longitude) {

        Circle searchArea = new Circle(
                new Point(longitude, latitude),
                new Distance(5, Metrics.KILOMETERS)
        );

        var results = redisTemplate.opsForGeo().radius(
                RIDER_GEO_KEY,
                searchArea,
                RedisGeoCommands.GeoRadiusCommandArgs
                        .newGeoRadiusArgs()
                        .includeDistance()
                        .sortAscending()
        );

        if (results == null) {
            return List.of();
        }

        List<Rider> eligibleRiders = new ArrayList<>();

        for (var result : results) {

            Long riderId = Long.valueOf(result.getContent().getName());

            Rider rider = riderRepository.findById(riderId).orElse(null);

            if (rider == null) {
                continue;
            }

            if (!Boolean.TRUE.equals(rider.getAvailable())) {
                continue;
            }

            if (rider.getLastSeenAt() == null ||
                    rider.getLastSeenAt().isBefore(
                            OffsetDateTime.now().minusSeconds(60))) {
                continue;
            }

            if (!Boolean.TRUE.equals(rider.getUser().isActive())
                    || rider.getUser().getAccountStatus() == null
                    || !rider.getUser().getAccountStatus().name().equals("ACTIVE")) {
                continue;
            }

            long activeAssignments =
                    assignmentRepository.countByRider_IdAndStatus(
                            riderId, AssignmentStatus.ACTIVE);

            if (activeAssignments >= rider.getCapacity()) {
                continue;
            }

            eligibleRiders.add(rider);
        }

        return eligibleRiders;
    }
}