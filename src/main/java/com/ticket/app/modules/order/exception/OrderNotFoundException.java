package com.ticket.app.modules.order.exception;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException() {
        super("Orden no encontrada.");
    }
}
