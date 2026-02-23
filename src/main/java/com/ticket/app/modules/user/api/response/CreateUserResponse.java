package com.ticket.app.modules.user.api.response;

public record CreateUserResponse(
        Long id,
        String email,
        String firstName,
        String lastName
) {
}
