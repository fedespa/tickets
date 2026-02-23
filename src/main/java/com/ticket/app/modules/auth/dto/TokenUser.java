package com.ticket.app.modules.auth.dto;

public record TokenUser(
        Long id,
        String email,
        boolean verified
) {
}
