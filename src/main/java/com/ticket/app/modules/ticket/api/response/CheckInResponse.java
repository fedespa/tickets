package com.ticket.app.modules.ticket.api.response;

import java.time.Instant;

public record CheckInResponse(
        boolean valid,
        String message,
        String ticketType,
        Instant usedAt
) {
}
