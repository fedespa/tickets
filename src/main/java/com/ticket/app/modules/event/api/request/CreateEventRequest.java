package com.ticket.app.modules.event.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateEventRequest(

        @NotBlank
        @Size(min = 1, max = 50)
        String title,

        @NotBlank
        @Size(min = 1, max = 500)
        String description,

        @NotNull
        Instant startAt,

        @NotNull
        Instant endAt,

        String address,

        String city,

        String country

) {
}
