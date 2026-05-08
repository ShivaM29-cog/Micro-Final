package com.cognizant.hospitalservice.exception;

import org.springframework.http.HttpStatus;

public class InvalidUserException extends AppException {

    public InvalidUserException(String message) {
        super(message, HttpStatus.UNAUTHORIZED);
    }

    public InvalidUserException(String message, Throwable cause) {
        super(message, HttpStatus.UNAUTHORIZED);
        initCause(cause);
    }
}
