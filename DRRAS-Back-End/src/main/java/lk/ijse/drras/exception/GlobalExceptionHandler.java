package lk.ijse.drras.exception;

import jakarta.validation.ConstraintViolationException;
import lk.ijse.drras.util.APIResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {


    // Validation Errors (@Valid request body)

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<APIResponse<Object>> handleValidationException(MethodArgumentNotValidException e) {

        Map<String, String> errors = new HashMap<>();

        e.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        return build(HttpStatus.BAD_REQUEST, "Validation failed", errors);
    }

    // Validation Errors (entity / method-level constraints)

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<APIResponse<Object>> handleConstraintViolationException(ConstraintViolationException e) {

        Map<String, String> errors = new HashMap<>();

        e.getConstraintViolations().forEach(violation ->
                errors.put(violation.getPropertyPath().toString(), violation.getMessage())
        );

        return build(HttpStatus.BAD_REQUEST, "Validation failed", errors);
    }


    // Business Exceptions (CustomException -> 400, ResourceNotFoundException -> 404, ...)

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<APIResponse<Object>> handleApiException(ApiException e) {

        return build(e.getStatus(), e.getMessage(), null);
    }


    // Illegal Argument (Bad Input)

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<APIResponse<Object>> handleIllegalArgumentException(IllegalArgumentException e) {

        return build(HttpStatus.BAD_REQUEST, "Invalid request", e.getMessage());
    }


    // Malformed or unreadable request body (bad JSON, unknown enum value, wrong field type)

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<APIResponse<Object>> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {

        return build(HttpStatus.BAD_REQUEST, "Malformed request body", null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<APIResponse<Object>> handleTypeMismatchException(MethodArgumentTypeMismatchException e) {

        return build(HttpStatus.BAD_REQUEST, "Invalid value for parameter '" + e.getName() + "'", null);
    }

    // Missing request parameter / header / path variable

    @ExceptionHandler(ServletRequestBindingException.class)
    public ResponseEntity<APIResponse<Object>> handleServletRequestBindingException(ServletRequestBindingException e) {

        return build(HttpStatus.BAD_REQUEST, e.getMessage(), null);
    }


    // HTTP protocol errors

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<APIResponse<Object>> handleMethodNotSupportedException(HttpRequestMethodNotSupportedException e) {

        return build(HttpStatus.METHOD_NOT_ALLOWED, "HTTP method " + e.getMethod() + " is not supported for this endpoint", null);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<APIResponse<Object>> handleMediaTypeNotSupportedException(HttpMediaTypeNotSupportedException e) {

        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Content type is not supported", null);
    }

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<APIResponse<Object>> handleNotFoundException(Exception e) {

        return build(HttpStatus.NOT_FOUND, "Endpoint not found", null);
    }


    // Database constraint violations (duplicate key, foreign key in use, ...)

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<APIResponse<Object>> handleDataIntegrityViolationException(DataIntegrityViolationException e) {

        log.warn("Data integrity violation: {}", e.getMostSpecificCause().getMessage());

        return build(HttpStatus.CONFLICT, "Request conflicts with existing data", null);
    }


    // Security errors raised inside controllers / services

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<APIResponse<Object>> handleAuthenticationException(AuthenticationException e) {

        return build(HttpStatus.UNAUTHORIZED, e.getMessage(), null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<APIResponse<Object>> handleAccessDeniedException(AccessDeniedException e) {

        return build(HttpStatus.FORBIDDEN, "Forbidden - Access denied", null);
    }


    // Catch-All Server Errors

    @ExceptionHandler(Exception.class)
    public ResponseEntity<APIResponse<Object>> handleGeneralException(Exception e) {

        log.error("Unhandled exception", e);

        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "Something went wrong. Please contact support.");
    }


    private ResponseEntity<APIResponse<Object>> build(HttpStatus status, String message, Object data) {

        return ResponseEntity.status(status)
                .body(new APIResponse<>(status.value(), message, data));
    }
}
