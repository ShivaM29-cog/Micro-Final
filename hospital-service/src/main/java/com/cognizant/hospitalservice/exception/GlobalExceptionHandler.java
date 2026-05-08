package com.cognizant.hospitalservice.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponse> handleAppException(AppException ex, WebRequest request) {
        log.error("AppException [{}]: {}", ex.getStatus(), ex.getMessage());
        return build(ex.getStatus().value(), ex.getMessage(), ex.getStatus(), request, "APP_ERROR");
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex, WebRequest request) {
        log.error("ResourceNotFoundException: {}", ex.getMessage());
        return build(HttpStatus.NOT_FOUND.value(), ex.getMessage(), HttpStatus.NOT_FOUND, request, "RESOURCE_NOT_FOUND");
    }

    @ExceptionHandler(EmptyDataException.class)
    public ResponseEntity<ErrorResponse> handleEmptyData(EmptyDataException ex, WebRequest request) {
        log.warn("EmptyDataException: {}", ex.getMessage());
        return build(HttpStatus.NO_CONTENT.value(), ex.getMessage(), HttpStatus.NO_CONTENT, request, "NO_DATA_FOUND");
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(BadRequestException ex, WebRequest request) {
        log.error("BadRequestException: {}", ex.getMessage());
        return build(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), HttpStatus.BAD_REQUEST, request, "BAD_REQUEST");
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResource(DuplicateResourceException ex, WebRequest request) {
        log.error("DuplicateResourceException: {}", ex.getMessage());
        return build(HttpStatus.CONFLICT.value(), ex.getMessage(), HttpStatus.CONFLICT, request, "DUPLICATE_RESOURCE");
    }

    @ExceptionHandler(InvalidOperationException.class)
    public ResponseEntity<ErrorResponse> handleInvalidOperation(InvalidOperationException ex, WebRequest request) {
        log.error("InvalidOperationException: {}", ex.getMessage());
        return build(HttpStatus.UNPROCESSABLE_ENTITY.value(), ex.getMessage(), HttpStatus.UNPROCESSABLE_ENTITY, request, "INVALID_OPERATION");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex, WebRequest request) {
        String msg = "Database constraint violation.";
        String errorCode = "DATA_CONSTRAINT_VIOLATION";

        if (ex.getMostSpecificCause() != null) {
            String detail = ex.getMostSpecificCause().getMessage();
            if (detail != null) {
                if (detail.contains("Duplicate entry")) {
                    msg = "Duplicate record already exists.";
                    errorCode = "DUPLICATE_ENTRY";
                } else if (detail.contains("foreign key")) {
                    msg = "Record is referenced by other data.";
                    errorCode = "FOREIGN_KEY_CONSTRAINT";
                }
            }
        }
        return build(HttpStatus.CONFLICT.value(), msg, HttpStatus.CONFLICT, request, errorCode);
    }

    @ExceptionHandler(EmptyResultDataAccessException.class)
    public ResponseEntity<ErrorResponse> handleEmptyResultDataAccess(EmptyResultDataAccessException ex, WebRequest request) {
        return build(HttpStatus.NO_CONTENT.value(), "No data found.", HttpStatus.NO_CONTENT, request, "NO_CONTENT");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, WebRequest request) {
        StringBuilder errors = new StringBuilder();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.append(error.getField()).append(": ").append(error.getDefaultMessage()).append("; ")
        );
        return build(HttpStatus.BAD_REQUEST.value(), errors.toString(), HttpStatus.BAD_REQUEST, request, "VALIDATION_ERROR");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, WebRequest request) {
        String typeName = (ex.getRequiredType() != null) ? ex.getRequiredType().getSimpleName() : "unknown";
        String msg = "Parameter '" + ex.getName() + "' must be of type " + typeName;
        return build(HttpStatus.BAD_REQUEST.value(), msg, HttpStatus.BAD_REQUEST, request, "TYPE_MISMATCH");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
        return build(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), HttpStatus.BAD_REQUEST, request, "ILLEGAL_ARGUMENT");
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NoHandlerFoundException ex, WebRequest request) {
        return build(HttpStatus.NOT_FOUND.value(), "Endpoint not found", HttpStatus.NOT_FOUND, request, "ENDPOINT_NOT_FOUND");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, WebRequest request) {
        log.error("Unhandled exception", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR, request, "INTERNAL_ERROR");
    }

    private ResponseEntity<ErrorResponse> build(int code, String msg, HttpStatus status, WebRequest request, String errorCode) {
        return new ResponseEntity<>(
                new ErrorResponse(code, msg, System.currentTimeMillis()),
                status);
    }
}
