package com.ticket.app.infraestructure.worker;

import com.rabbitmq.client.Channel;
import com.ticket.app.infraestructure.queue.QueueErrorConfig;
import com.ticket.app.infraestructure.queue.RabbitErrorHandler;
import com.ticket.app.infraestructure.queue.TicketRabbitConfig;
import com.ticket.app.modules.ticket.event.PurchaseCompletedEvent;
import com.ticket.app.modules.ticket.exception.TemporaryTicketException;
import com.ticket.app.modules.ticket.service.ITicketService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Component
public class TicketConsumer {

    private static final int MAX_RETRIES = 3;

    private final RabbitErrorHandler rabbitErrorHandler;
    private final QueueErrorConfig ticketErrorConfig;
    private final ITicketService ticketService;

    public TicketConsumer(
            RabbitErrorHandler rabbitErrorHandler,
            @Qualifier("ticketErrorConfig") QueueErrorConfig ticketErrorConfig,
            ITicketService ticketService
    ) {
        this.rabbitErrorHandler = rabbitErrorHandler;
        this.ticketErrorConfig = ticketErrorConfig;
        this.ticketService = ticketService;
    }

    @RabbitListener(
            queues = TicketRabbitConfig.TICKET_QUEUE,
            ackMode = "MANUAL"
    )
    public void handleTicketCreated(PurchaseCompletedEvent event, Message message, Channel channel) throws IOException {

        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        int retries = getRetryCount(message);

        try {
            this.ticketService.generateQrAndSendPdf(event);
            channel.basicAck(deliveryTag, false);
        } catch (TemporaryTicketException ex) {

            if (retries >= MAX_RETRIES) {
                this.rabbitErrorHandler.sendToDlq(message, this.ticketErrorConfig);
                channel.basicAck(deliveryTag, false);
                return;
            }

            this.rabbitErrorHandler.sendToRetry(message, this.ticketErrorConfig);
            channel.basicAck(deliveryTag, false);

        } catch (Exception ex) {
            this.rabbitErrorHandler.sendToDlq(message, this.ticketErrorConfig);
            channel.basicAck(deliveryTag, false);
        }

    }

    private int getRetryCount(Message message) {
        List<Map<String, Object>> xDeath =
                (List<Map<String, Object>>) message
                        .getMessageProperties()
                        .getHeaders()
                        .get("x-death");

        if (xDeath == null) {
            return 0;
        }

        for (Map<String, Object> death : xDeath) {
            String queue = (String) death.get("queue");

            if (TicketRabbitConfig.TICKET_QUEUE.equals(queue)) {
                return ((Long) death.get("count")).intValue();
            }
        }

        return 0;
    }

}
