package com.ticket.app.infraestructure.queue;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmailVerificationRabbitConfig {

    public static final String EMAIL_DLX = "email.dlx";

    public static final String EMAIL_QUEUE = "user.email.queue";
    public static final String EMAIL_RETRY_QUEUE = "email.retry.queue";
    public static final String EMAIL_DLQ_QUEUE = "email.dlq.queue";

    public static final String EMAIL_RETRY_KEY = "email.retry";
    public static final String EMAIL_DEAD_KEY = "email.dead";

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(EMAIL_DLX);
    }

    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable(EMAIL_QUEUE)
                .withArgument("x-dead-letter-exchange", EMAIL_DLX)
                .withArgument("x-dead-letter-routing-key", EMAIL_DEAD_KEY)
                .build();
    }

    @Bean
    public Queue emailDLQ(){
        return QueueBuilder.durable(EMAIL_DLQ_QUEUE).build();
    }

    @Bean
    public Queue retryQueue(){
        return QueueBuilder.durable(EMAIL_RETRY_QUEUE)
                .withArgument("x-message-ttl", 5000)
                .withArgument("x-dead-letter-exchange", UserRabbitConfig.USER_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", UserRabbitConfig.USER_CREATED_KEY)
                .build();
    }

    @Bean
    public Binding userCreatedBinding(TopicExchange userExchange){
        return BindingBuilder
                .bind(emailQueue())
                .to(userExchange)
                .with(UserRabbitConfig.USER_CREATED_KEY);
    }

    @Bean
    public Binding retryBinding(){
        return BindingBuilder
                .bind(retryQueue())
                .to(deadLetterExchange())
                .with(EMAIL_RETRY_KEY);
    }

    @Bean
    public Binding dlqBinding() {
        return BindingBuilder
                .bind(emailDLQ())
                .to(deadLetterExchange())
                .with(EMAIL_DEAD_KEY);
    }

    @Bean("emailErrorConfig")
    public QueueErrorConfig emailErrorConfig() {
        return new QueueErrorConfig(
                EmailVerificationRabbitConfig.EMAIL_DLX,
                EmailVerificationRabbitConfig.EMAIL_RETRY_KEY,
                EmailVerificationRabbitConfig.EMAIL_DEAD_KEY
        );
    }

}
