package com.ticket.app.modules.purchase.api.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemRequest(

        @NotNull
        Long ticketTypeId,

        @Positive
        Integer quantity
) {
}
