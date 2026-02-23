package com.ticket.app.modules.coupon.api.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateCouponRequest(

        @Size(min = 4, max = 20)
        String code,

        @NotNull
        Instant expiresAt,

        Integer maxUses

) {
}
