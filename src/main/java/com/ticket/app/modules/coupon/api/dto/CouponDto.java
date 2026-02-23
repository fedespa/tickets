package com.ticket.app.modules.coupon.api.dto;

import java.time.Instant;

public record CouponDto(
        Long id,
        String code,
        Instant expiresAt,
        Integer maxUses,
        int usedCount
) {
}
