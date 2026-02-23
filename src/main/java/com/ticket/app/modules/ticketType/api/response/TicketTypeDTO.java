package com.ticket.app.modules.ticketType.api.response;

import java.math.BigDecimal;

public record TicketTypeDTO(
        Long id,
        String name,
        BigDecimal price,
        Integer availableStock
) {
}
