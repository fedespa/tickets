package com.ticket.app.modules.promotion.exceptions;

public class PromotionNotFoundException extends PromotionException {
    public PromotionNotFoundException() {
        super("Promoción no encontrada.");
    }
}
