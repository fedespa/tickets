package com.ticket.app.modules.order.model;

public enum OrderStatus {
    CREATED,
    /** El usuario ha sido redirigido a Mercado Pago y estamos esperando el Webhook */
    PENDING,
    /** Mercado Pago confirmó el éxito del pago. Listo para generar tickets */
    PAID,
    /** El pago fue rechazado por la pasarela (ej: tarjeta sin fondos) */
    FAILED,
    /** El tiempo de reserva expiró (ej: pasaron 10 min sin pagar) y el stock se liberó */
    EXPIRED,
    /** La orden fue cancelada manualmente por el usuario o administrador */
    CANCELLED,
    /** El pago fue devuelto al usuario (Refund) */
    REFUNDED
}
