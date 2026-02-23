package com.ticket.app.modules.promotion.service;

import com.ticket.app.modules.promotion.model.Promotion;

import java.math.BigDecimal;

public interface IPromotionCalculator {

    boolean supports(Promotion promotion);

    BigDecimal calculatePrice(BigDecimal basePrice, int quantity, Promotion promotion);

}
