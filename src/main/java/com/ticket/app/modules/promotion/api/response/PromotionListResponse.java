package com.ticket.app.modules.promotion.api.response;

import java.util.List;

public record PromotionListResponse (
        List<PromotionDto> promotions
) {
}
