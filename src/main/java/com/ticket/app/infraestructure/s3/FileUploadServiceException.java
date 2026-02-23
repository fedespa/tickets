package com.ticket.app.infraestructure.s3;

public class FileUploadServiceException extends RuntimeException {
    public FileUploadServiceException(String message) {
        super(message);
    }
}
