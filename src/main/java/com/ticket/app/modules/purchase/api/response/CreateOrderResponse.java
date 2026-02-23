package com.ticket.app.modules.purchase.api.response;

public record CreateOrderResponse(
        Long orderId,
        String paymentLink
) {
}
