package com.ticket.app.modules.ticket.api.dto;

public record TicketWithQr(
        String eventName,
        String ticketName,
        byte[] qrBytes
) {}