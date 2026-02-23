package com.ticket.app.modules.event.api.response;

import java.time.Instant;

public record EventViewDTO(
        String title,
        Instant startAt,
        Instant endAt,
        String coverImageUrl,
        String address,
        String city
) {
}
