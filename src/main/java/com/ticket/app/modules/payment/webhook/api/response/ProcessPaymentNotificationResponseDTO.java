package com.ticket.app.modules.payment.webhook.api.response;

public record ProcessPaymentNotificationResponseDTO(
        boolean success,
        String updatedStatus // e.g., "APPROVED", "REJECTED"
) {
}
