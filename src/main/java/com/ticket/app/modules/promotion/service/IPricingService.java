package com.ticket.app.modules.promotion.service;

import com.ticket.app.modules.promotion.api.request.PriceResult;
import com.ticket.app.modules.ticketType.model.TicketType;

public interface IPricingService {

    PriceResult calculatePrice(
            TicketType ticketType,
            int quantity,
            String couponCode
    );

}
