package com.ticket.app.shared.exception;

public class TemporaryEmailException extends RuntimeException {

  public TemporaryEmailException(String message) {
    super(message);
  }

  public TemporaryEmailException(String message, Throwable cause) {
    super(message, cause);
  }
}
