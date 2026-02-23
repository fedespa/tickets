package com.ticket.app.modules.ticket.service;

import com.ticket.app.modules.order.model.Order;
import com.ticket.app.modules.ticket.api.request.CheckInRequest;
import com.ticket.app.modules.ticket.api.response.CheckInResponse;
import com.ticket.app.modules.ticket.event.PurchaseCompletedEvent;
import com.ticket.app.modules.ticket.model.Ticket;

import java.util.List;

public interface ITicketService {

    List<Ticket> createTickets(Order order);
    void generateQrAndSendPdf(PurchaseCompletedEvent event);

    CheckInResponse validateTicket(CheckInRequest request);

}
