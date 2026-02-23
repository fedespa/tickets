package com.ticket.app.modules.ticket.event;

import com.ticket.app.modules.ticket.api.dto.TicketData;

import java.util.List;

public record PurchaseCompletedEvent(
    String userEmail,
    List<TicketData> tickets
) {
}
