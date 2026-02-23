package com.ticket.app.modules.ticket.api.request;

import java.util.UUID;

public record CheckInRequest (
        UUID qrToken
) {
}
