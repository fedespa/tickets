package com.ticket.app.modules.ticket.exception;

public class TemporaryTicketException extends RuntimeException {

  public TemporaryTicketException(String message) {
    super(message);
  }

  public TemporaryTicketException(String message, Throwable cause) {
    super(message, cause);
  }

}
