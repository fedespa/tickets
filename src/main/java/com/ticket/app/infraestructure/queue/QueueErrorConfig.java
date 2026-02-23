package com.ticket.app.infraestructure.queue;

public record QueueErrorConfig(
        String deadLetterExchange,
        String retryRoutingKey,
        String deadRoutingKey
) {
}
