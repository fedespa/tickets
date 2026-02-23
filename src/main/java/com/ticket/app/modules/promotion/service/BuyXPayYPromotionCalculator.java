package com.ticket.app.modules.promotion.service;

import com.ticket.app.modules.promotion.model.Promotion;
import com.ticket.app.modules.promotion.model.PromotionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class BuyXPayYPromotionCalculator implements IPromotionCalculator {

    @Override
    public boolean supports(Promotion promotion) {
        return promotion.getType() == PromotionType.BUX_X_PAY_Y;
    }

    @Override
    public BigDecimal calculatePrice(BigDecimal basePrice, int quantity, Promotion promotion) {

        int buy = promotion.getBuyQuantity();
        int pay = promotion.getPayQuantity();

        if (buy <= 0) {
            throw new IllegalStateException("Invalid promotion: buy must be > 0");
        }

        if (pay > buy) {
            throw new IllegalStateException("Invalid promotion: pay cannot exceed buy");
        }

        if (quantity < buy) {
            return basePrice.multiply(BigDecimal.valueOf(quantity));
        }

        int groups = quantity / buy;
        int remainder = quantity % buy;

        int payableTickets = (groups * pay) + remainder;

        return basePrice.multiply(BigDecimal.valueOf(payableTickets));

    }
}
