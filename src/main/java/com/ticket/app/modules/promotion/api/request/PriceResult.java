package com.ticket.app.modules.promotion.api.request;

import com.ticket.app.modules.promotion.model.Promotion;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PriceResult (

        @NotNull
        BigDecimal baseUnitPrice,

        BigDecimal discountedUnitPrice,

        BigDecimal subTotal,

        BigDecimal discountAmount,

        @NotNull
        BigDecimal finalPrice,

        Promotion appliedPromotion

) {
}
