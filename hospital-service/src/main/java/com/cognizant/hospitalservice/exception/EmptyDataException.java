package com.cognizant.hospitalservice.exception;

import org.springframework.http.HttpStatus;

public class EmptyDataException extends AppException {
    public EmptyDataException(String message) {
        super(message, HttpStatus.NO_CONTENT);
    }
}
