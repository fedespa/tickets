package com.ticket.app.infraestructure.worker;

import com.rabbitmq.client.Channel;
import com.ticket.app.infraestructure.notification.EmailService;
import com.ticket.app.infraestructure.queue.EmailVerificationRabbitConfig;
import com.ticket.app.infraestructure.queue.QueueErrorConfig;
import com.ticket.app.infraestructure.queue.RabbitErrorHandler;
import com.ticket.app.modules.user.events.UserCreatedEvent;
import jakarta.mail.MessagingException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Component
public class EmailConsumer {

    private static final int MAX_RETRIES = 2;

    private final RabbitErrorHandler rabbitErrorHandler;
    private final QueueErrorConfig emailErrorConfig;
    private final EmailService emailService;

    public EmailConsumer(
            RabbitErrorHandler rabbitErrorHandler,
            @Qualifier("emailErrorConfig") QueueErrorConfig emailErrorConfig,
            EmailService emailService
    ) {
        this.rabbitErrorHandler = rabbitErrorHandler;
        this.emailErrorConfig = emailErrorConfig;
        this.emailService = emailService;
    }

    @RabbitListener(queues = EmailVerificationRabbitConfig.EMAIL_QUEUE, ackMode = "MANUAL")
    public void handleUserCreated(UserCreatedEvent event, Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        int retries = getRetryCount(message);

        try {
            this.emailService.sendVerificationEmail(event);
            channel.basicAck(deliveryTag, false);
        } catch (MailAuthenticationException ex) {
            this.rabbitErrorHandler.sendToDlq(message, this.emailErrorConfig);
            channel.basicAck(deliveryTag, false);
        } catch (MessagingException | MailException  ex) {
            if (retries >= MAX_RETRIES) {
                this.rabbitErrorHandler.sendToDlq(message, this.emailErrorConfig);

                channel.basicAck(deliveryTag, false);
                return;
            }

            this.rabbitErrorHandler.sendToRetry(message, this.emailErrorConfig);

            channel.basicAck(deliveryTag, false);
        } catch (Exception ex) {
            this.rabbitErrorHandler.sendToDlq(message, this.emailErrorConfig);

            channel.basicAck(deliveryTag, false);
        }

    }

    private int getRetryCount(Message message) {
        List<Map<String, Object>> xDeath =
                (List<Map<String, Object>>) message
                        .getMessageProperties()
                        .getHeaders()
                        .get("x-death");

        if (xDeath == null || xDeath.isEmpty()) {
            return 0;
        }

        for (Map<String, Object> death : xDeath) {
            String queue = (String) death.get("queue");

            if (EmailVerificationRabbitConfig.EMAIL_QUEUE.equals(queue)) {
                return ((Long) death.get("count")).intValue();
            }
        }

        return 0;
    }

}