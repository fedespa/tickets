package com.ticket.app.modules.promotion.api.response;

import com.ticket.app.modules.promotion.model.PromotionType;

import java.math.BigDecimal;
import java.time.Instant;

public record PromotionDto(
        Long id,
        PromotionType type,
        Integer buyQuantity,
        Integer payQuantity,
        BigDecimal percentage,
        boolean requiresCoupon,
        Integer maxTickets,
        Integer usedTickets,
        Instant validFrom,
        Instant validUntil
) {
}
