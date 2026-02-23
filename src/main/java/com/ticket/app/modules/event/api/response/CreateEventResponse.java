package com.ticket.app.modules.event.api.response;

import com.ticket.app.modules.event.model.EventStatus;

import java.time.Instant;

public record CreateEventResponse(
        Long id,
        String title,
        String description,
        Instant startAt,
        Instant endAt,
        String address,
        String city,
        String country,
        EventStatus status,
        String coverImageUrl
) {

}
