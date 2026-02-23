package com.ticket.app.infraestructure.queue;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RabbitErrorHandler {

    private final RabbitTemplate rabbitTemplate;

    public void sendToRetry(Object message, QueueErrorConfig config){
        this.rabbitTemplate.convertAndSend(
                config.deadLetterExchange(),
                config.retryRoutingKey(),
                message
        );
    }

    public void sendToDlq(Object message, QueueErrorConfig config){
        this.rabbitTemplate.convertAndSend(
                config.deadLetterExchange(),
                config.deadRoutingKey(),
                message
        );
    }

}
