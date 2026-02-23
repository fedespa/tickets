package com.ticket.app.infraestructure.messaging;

import com.ticket.app.infraestructure.queue.TicketRabbitConfig;
import com.ticket.app.infraestructure.queue.UserRabbitConfig;
import com.ticket.app.modules.ticket.event.PurchaseCompletedEvent;
import com.ticket.app.modules.ticket.event.TicketEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RabbitTicketEventPublisher implements TicketEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void publishTicketCreated(PurchaseCompletedEvent event) {
        this.rabbitTemplate.convertAndSend(
                UserRabbitConfig.USER_EXCHANGE,
                TicketRabbitConfig.TICKET_ROUTING_KEY,
                event
        );
    }

}
