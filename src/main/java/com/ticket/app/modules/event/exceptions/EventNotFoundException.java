package com.ticket.app.modules.event.exceptions;

public class EventNotFoundException extends EventException {
  public EventNotFoundException() {
    super("El evento no existe.");
  }
}
