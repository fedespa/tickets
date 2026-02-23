package com.ticket.app.infraestructure.messaging;

import com.ticket.app.infraestructure.queue.UserRabbitConfig;
import com.ticket.app.modules.user.events.UserCreatedEvent;
import com.ticket.app.modules.user.events.UserEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RabbitUserEventPublisher implements UserEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void publishUserCreated(UserCreatedEvent event) {
        this.rabbitTemplate.convertAndSend(
                UserRabbitConfig.USER_EXCHANGE,
                UserRabbitConfig.USER_CREATED_KEY,
                event
        );
    }

}
