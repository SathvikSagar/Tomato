
package com.tomato.tomato_live.tracking.dto;

import java.time.OffsetDateTime;

public record TrackingUpdateResponse(
        Long orderId,
        Long riderId,
        Double latitude,
        Double longitude,
        String orderStatus,
        Integer etaMinutes,
        OffsetDateTime updatedAt
) {}
