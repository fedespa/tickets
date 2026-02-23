package com.ticket.app.modules.purchase.api.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateOrderRequest(

        @NotEmpty
        List<ItemRequest> items,

        String couponCode,

        @Valid
        BuyerRequest buyer

) {
}
