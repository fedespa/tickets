package com.ticket.app.modules.order.service;

import com.ticket.app.modules.payment.model.Payment;

public interface IOrderService {

    void updateOrderStatusFromPayment(Payment payment);

}
