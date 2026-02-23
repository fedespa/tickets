package com.ticket.app.infraestructure.queue;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TicketRabbitConfig {

    public static final String TICKET_QUEUE = "ticket.email.queue";
    public static final String TICKET_RETRY_QUEUE = "ticket.retry.queue";
    public static final String TICKET_DLQ_QUEUE = "ticket.dlq.queue";

    public static final String TICKET_ROUTING_KEY = "ticket.created";
    public static final String TICKET_RETRY_KEY = "ticket.retry";
    public static final String TICKET_DEAD_KEY = "ticket.dead";

    public static final String TICKET_DLX = "ticket.dlx";

    @Bean
    public DirectExchange ticketDeadLetterExchange() {
        return new DirectExchange(TICKET_DLX);
    }

    @Bean
    public Queue ticketQueue() {
        return QueueBuilder.durable(TICKET_QUEUE)
                .withArgument("x-dead-letter-exchange", TICKET_DLX)
                .withArgument("x-dead-letter-routing-key", TICKET_DEAD_KEY)
                .build();
    }

    @Bean
    public Queue ticketRetryQueue() {
        return QueueBuilder.durable(TICKET_RETRY_QUEUE)
                .withArgument("x-message-ttl", 10000)
                .withArgument("x-dead-letter-exchange", UserRabbitConfig.USER_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", TICKET_ROUTING_KEY)
                .build();
    }

    @Bean
    public Queue ticketDLQ(){
        return QueueBuilder.durable(TICKET_DLQ_QUEUE).build();
    }

    @Bean
    public Binding ticketBinding(TopicExchange userExchange){
        return BindingBuilder
                .bind(ticketQueue())
                .to(userExchange)
                .with(TICKET_ROUTING_KEY);
    }

    @Bean
    public Binding ticketRetryBinding(){
        return BindingBuilder
                .bind(ticketRetryQueue())
                .to(ticketDeadLetterExchange())
                .with(TICKET_RETRY_KEY);
    }

    @Bean
    public Binding ticketDlqBinding(){
        return BindingBuilder
                .bind(ticketDLQ())
                .to(ticketDeadLetterExchange())
                .with(TICKET_DEAD_KEY);
    }

    @Bean("ticketErrorConfig")
    public QueueErrorConfig ticketErrorConfig() {
        return new QueueErrorConfig(
                TicketRabbitConfig.TICKET_DLX,
                TicketRabbitConfig.TICKET_RETRY_KEY,
                TicketRabbitConfig.TICKET_DEAD_KEY
        );
    }

}
