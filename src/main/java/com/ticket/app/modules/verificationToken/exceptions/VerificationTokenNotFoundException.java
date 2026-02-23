package com.ticket.app.modules.verificationToken.exceptions;

public class VerificationTokenNotFoundException extends VerificationTokenException {
    public VerificationTokenNotFoundException() {
        super("El token de verificación proporcionado no existe.");
    }
}
