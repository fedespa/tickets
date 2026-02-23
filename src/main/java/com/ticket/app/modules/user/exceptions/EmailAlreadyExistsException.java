package com.ticket.app.modules.user.exceptions;

public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException() {
        super("El email ya está registrado:");
    }

}
