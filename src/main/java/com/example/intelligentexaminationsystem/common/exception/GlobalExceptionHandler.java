package com.example.intelligentexaminationsystem.common.exception;

import com.example.intelligentexaminationsystem.common.api.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.StringJoiner;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class, ConstraintViolationException.class})
    public ResponseEntity<ApiResponse<Void>> handleValidationException(Exception exception) {
        return ResponseEntity.badRequest().body(ApiResponse.fail(extractValidationMessage(exception)));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetail> handleResponseStatusException(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode()).body(exception.getBody());
    }

    @ExceptionHandler(ErrorResponseException.class)
    public ResponseEntity<ProblemDetail> handleErrorResponseException(ErrorResponseException exception) {
        return ResponseEntity.status(exception.getStatusCode()).body(exception.getBody());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception exception) {
        return ResponseEntity.internalServerError().body(ApiResponse.fail(messageOrFallback(exception.getMessage(), "Internal server error")));
    }

    private String extractValidationMessage(Exception exception) {
        if (exception instanceof MethodArgumentNotValidException ex) {
            StringJoiner joiner = new StringJoiner("; ");
            ex.getBindingResult().getFieldErrors().forEach(error -> joiner.add(error.getField() + ": " + error.getDefaultMessage()));
            ex.getBindingResult().getGlobalErrors().forEach(error -> joiner.add(error.getObjectName() + ": " + error.getDefaultMessage()));
            return messageOrFallback(joiner.toString(), "Validation failed");
        }

        if (exception instanceof BindException ex) {
            StringJoiner joiner = new StringJoiner("; ");
            ex.getBindingResult().getFieldErrors().forEach(error -> joiner.add(error.getField() + ": " + error.getDefaultMessage()));
            ex.getBindingResult().getGlobalErrors().forEach(error -> joiner.add(error.getObjectName() + ": " + error.getDefaultMessage()));
            return messageOrFallback(joiner.toString(), "Validation failed");
        }

        if (exception instanceof ConstraintViolationException ex) {
            StringJoiner joiner = new StringJoiner("; ");
            ex.getConstraintViolations().forEach(violation -> joiner.add(violation.getPropertyPath() + ": " + violation.getMessage()));
            return messageOrFallback(joiner.toString(), "Validation failed");
        }

        return "Validation failed";
    }

    private String messageOrFallback(String message, String fallback) {
        return message == null || message.isBlank() ? fallback : message;
    }
}
