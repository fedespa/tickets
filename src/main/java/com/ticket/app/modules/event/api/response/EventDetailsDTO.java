package com.ticket.app.modules.event.api.response;

import com.ticket.app.modules.ticketType.api.response.TicketTypeWithPromotionsDTO;
import jakarta.validation.constraints.NotEmpty;

import java.time.Instant;
import java.util.List;

public record EventDetailsDTO(
        String title,

        String description,

        Instant startAt,

        Instant endAt,

        String address,
        String city,
        String country,

        String coverImageUrl,

        @NotEmpty
        List<TicketTypeWithPromotionsDTO> ticketTypes

) {
}
