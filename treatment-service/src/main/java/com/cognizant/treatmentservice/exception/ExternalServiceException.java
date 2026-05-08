package com.cognizant.treatmentservice.exception;

public class ExternalServiceException extends RuntimeException {
    private final int status;

    public ExternalServiceException(String message, int status) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
