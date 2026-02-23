package com.ticket.app.infraestructure.notification;

public record EmailRequest(
        String to,
        String subject,
        String htmlBody
) {
}
