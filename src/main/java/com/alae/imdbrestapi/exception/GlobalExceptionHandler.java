package com.alae.imdbrestapi.exception;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ResponseError> handleConstraintViolation(ConstraintViolationException exception) {
        var errors = new LinkedHashMap<String, String>();
        for (var violation : exception.getConstraintViolations()) {
            errors.put(violation.getPropertyPath().toString(), violation.getMessage());
        }
        return build(HttpStatus.BAD_REQUEST, errors);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ResponseError> handleBadRequest(BadRequestException exception) {
        return build(HttpStatus.BAD_REQUEST, Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ResponseError> handleNotFound(NotFoundException exception) {
        return build(HttpStatus.NOT_FOUND, Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ResponseError> handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        var message = String.format("invalid value '%s' for parameter '%s'", exception.getValue(), exception.getName());
        return build(HttpStatus.BAD_REQUEST, Map.of("message", message));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ResponseError> handleMethodNotSupported(HttpRequestMethodNotSupportedException exception) {
        var message = String.format("http method '%s' is not supported. Supported methods are %s",
                exception.getMethod(), Arrays.toString(exception.getSupportedMethods()));
        return build(HttpStatus.METHOD_NOT_ALLOWED, Map.of("message", message));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseError> handleMessageNotReadable(HttpMessageNotReadableException exception) {
        return build(HttpStatus.BAD_REQUEST, Map.of("message", exception.getMostSpecificCause().getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseError> handleUnexpected(Exception exception) {
        log.error("unexpected error", exception);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, Map.of("message", "unexpected server error"));
    }

    private static ResponseEntity<ResponseError> build(HttpStatus status, Map<String, String> errors) {
        return ResponseEntity.status(status).body(new ResponseError(status.value(), errors));
    }
}
