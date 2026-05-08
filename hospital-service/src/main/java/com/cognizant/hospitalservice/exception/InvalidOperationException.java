package com.cognizant.hospitalservice.exception;

import org.springframework.http.HttpStatus;

public class InvalidOperationException extends AppException {
    public InvalidOperationException(String message) {
        super(message, HttpStatus.UNPROCESSABLE_ENTITY);
    }
}
