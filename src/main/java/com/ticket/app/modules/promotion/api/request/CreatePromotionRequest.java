package com.ticket.app.modules.promotion.api.request;

import com.ticket.app.modules.promotion.model.PromotionType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;

public record CreatePromotionRequest(

        @NotNull
        PromotionType type,

        Integer buyQuantity,
        Integer payQuantity,

        BigDecimal percentage,

        @NotNull
        boolean requiresCoupon,

        Integer maxTickets,

        Instant validFrom,
        Instant validUntil

) {
}
