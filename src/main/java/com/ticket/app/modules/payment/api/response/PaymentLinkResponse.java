package com.ticket.app.modules.payment.api.response;

public record PaymentLinkResponse(
        String preferenceId,
        String paymentUrl
) {
}
