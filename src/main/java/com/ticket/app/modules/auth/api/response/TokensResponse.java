package com.ticket.app.modules.auth.api.response;

public record TokensResponse(
        String accessToken,
        String refreshToken
) {
}
