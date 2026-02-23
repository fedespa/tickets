package com.ticket.app.modules.ticket.api.dto;

import java.util.UUID;

public record TicketData(
        UUID qrToken,
        String ticketName,
        String eventName
) {
}
