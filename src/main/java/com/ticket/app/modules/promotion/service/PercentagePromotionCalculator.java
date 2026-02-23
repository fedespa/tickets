package com.ticket.app.modules.promotion.service;

import com.ticket.app.modules.promotion.model.Promotion;
import com.ticket.app.modules.promotion.model.PromotionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PercentagePromotionCalculator implements IPromotionCalculator {

    @Override
    public boolean supports(Promotion promotion) {
        return promotion.getType() == PromotionType.PERCENTAGE;
    }

    @Override
    public BigDecimal calculatePrice(BigDecimal basePrice, int quantity, Promotion promotion) {

        BigDecimal total = basePrice.multiply(BigDecimal.valueOf(quantity));

        BigDecimal discount = total
                .multiply(promotion.getPercentage())
                .divide(BigDecimal.valueOf(100));

        return total.subtract(discount);
    }

}
