package com.cognizant.userservice.exception;

import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final String DUPLICATE_REGISTRATION_MESSAGE =
            "This email/phone number already exists. Please try logging in instead.";

    // IMPORTANT: This handles @PreAuthorize failures (Both Role and Ownership)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        // This will trigger if an Admin tries to enter or a Patient targets someone else
        return build(
                HttpStatus.FORBIDDEN.value(),
                "Access Denied: You can only update your own patient profile.",
                HttpStatus.FORBIDDEN
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        // Collects the first validation error found
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .findFirst()
                .orElse("Validation error");
        return build(HttpStatus.BAD_REQUEST.value(), msg, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponse> handleAppException(AppException ex) {
        log.error("AppException [{}]: {}", ex.getStatus(), ex.getMessage());
        return build(ex.getStatus().value(), ex.getMessage(), ex.getStatus());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        String msg = "Database constraint violation: a record with these values already exists.";

        if (ex.getMostSpecificCause() != null) {
            String detail = ex.getMostSpecificCause().getMessage();
            if (detail != null) {
                if (detail.contains("email") || detail.contains("phone") || detail.contains("contact")) {
                    msg = DUPLICATE_REGISTRATION_MESSAGE;
                } else if (detail.contains("uk_schedule") || detail.contains("schedule")) {
                    msg = "A schedule slot already exists for this doctor on this date and time.";
                } else if (detail.contains("Cannot delete") || detail.contains("foreign key")) {
                    msg = "Cannot delete: this record is referenced by other data (appointments, resources, etc.).";
                }
            }
        }
        log.error("DataIntegrityViolation: {}", ex.getMostSpecificCause() != null
                ? ex.getMostSpecificCause().getMessage() : ex.getMessage());
        return build(HttpStatus.CONFLICT.value(), msg, HttpStatus.CONFLICT);
    }


    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {

        String typeName = (ex.getRequiredType() != null)
                ? ex.getRequiredType().getSimpleName()
                : "unknown";
        String msg = "Parameter '" + ex.getName() + "' must be of type " + typeName;
        return build(HttpStatus.BAD_REQUEST.value(), msg, HttpStatus.BAD_REQUEST);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        log.error("Unhandled exception: {}", ex.getMessage(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected internal server error occurred.",
                HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<ErrorResponse> build(int code, String msg, HttpStatus status) {
        return new ResponseEntity<>(new ErrorResponse(code, msg, System.currentTimeMillis()), status);
    }
}
