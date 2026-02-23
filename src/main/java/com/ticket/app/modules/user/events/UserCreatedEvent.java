package com.ticket.app.modules.user.events;

public record UserCreatedEvent(
        Long userId,
        String email,
        String verificationToken
) {
}
