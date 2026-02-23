package com.ticket.app.modules.refreshToken.exceptions;

public class TokenInvalidException extends TokenException {
    public TokenInvalidException(String message) {
        super(message);
    }
}