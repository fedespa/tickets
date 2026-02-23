package com.ticket.app.modules.payment.webhook.api.request;

public record ProcessPaymentNotificationRequestDTO(
        String resourceId,
        String resourceType
) {
}
