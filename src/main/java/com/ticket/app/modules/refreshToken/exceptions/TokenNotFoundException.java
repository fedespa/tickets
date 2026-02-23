package com.ticket.app.modules.refreshToken.exceptions;

public class TokenNotFoundException extends TokenException {
  public TokenNotFoundException() {
    super("El refresh token proporcionado no existe.");
  }
}