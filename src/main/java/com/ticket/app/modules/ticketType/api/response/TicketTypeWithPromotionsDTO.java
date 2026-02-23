package com.ticket.app.modules.ticketType.api.response;

import com.ticket.app.modules.promotion.api.response.PromotionDto;

import java.math.BigDecimal;
import java.util.List;

public record TicketTypeWithPromotionsDTO(
        Long id,

        String name,

        BigDecimal price,

        Integer availableStock,

        List<PromotionDto> promotions

) {
}
