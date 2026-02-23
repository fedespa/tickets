package com.ticket.app.modules.ticket.event;

public interface TicketEventPublisher {

    void publishTicketCreated(PurchaseCompletedEvent event);

}
