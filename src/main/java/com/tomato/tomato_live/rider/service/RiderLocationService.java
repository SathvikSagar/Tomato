package com.tomato.tomato_live.rider.service;

import java.time.OffsetDateTime;

import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.rider.entity.Rider;
import com.tomato.tomato_live.rider.repository.RiderRepository;

@Service
public class RiderLocationService {

    private static final String RIDER_GEO_KEY = "riders:locations";

    private final RedisTemplate<String, String> redisTemplate;
    private final RiderRepository riderRepository;

    public RiderLocationService(
            RedisTemplate<String, String> redisTemplate,
            RiderRepository riderRepository) {
        this.redisTemplate = redisTemplate;
        this.riderRepository = riderRepository;
    }

    @Transactional
    public void updateLocation(Long riderId, Double latitude, Double longitude) {

        Rider rider = riderRepository.findById(riderId)
                .orElseThrow(() -> new RuntimeException("Rider not found"));

        if (!Boolean.TRUE.equals(rider.getUser().isActive())
                || rider.getUser().getAccountStatus() == null
                || !rider.getUser().getAccountStatus().name().equals("ACTIVE")) {
            throw new RuntimeException("Rider account is not active");
        }

        OffsetDateTime now = OffsetDateTime.now();

        // Update Redis GEO
        redisTemplate.opsForGeo().add(
                RIDER_GEO_KEY,
                new Point(longitude, latitude),
                riderId.toString()
        );

        // Store last-seen timestamp
        redisTemplate.opsForValue().set(
                "rider:last_seen:" + riderId,
                now.toString()
        );

        // Update PostgreSQL
        rider.setLastSeenAt(now);
        riderRepository.save(rider);
    }
}