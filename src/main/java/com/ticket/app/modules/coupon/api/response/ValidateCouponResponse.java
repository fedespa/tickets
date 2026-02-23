package com.ticket.app.modules.coupon.api.response;

import com.ticket.app.modules.promotion.api.response.PromotionDto;

public record ValidateCouponResponse(
        PromotionDto promotion
) {
}
