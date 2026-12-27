
package com.tomato.tomato_live.support.dto;

public record SupportAskResponse(
    Long orderId,
    String answer,
    String orderStatus,
    String delayReason
) {}
