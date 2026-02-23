package com.ticket.app.shared.exception;

public record ErrorResponse(
        String message,
        int status
) {
}
