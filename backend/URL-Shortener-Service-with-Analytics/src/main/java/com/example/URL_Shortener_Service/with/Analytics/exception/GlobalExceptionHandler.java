package com.example.URL_Shortener_Service.with.Analytics.exception;

import com.example.URL_Shortener_Service.with.Analytics.model.dto.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Global Exception Handler for the URL Shortener Service
 * Catches all exceptions and returns standardized error responses
 */
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<ValidationError>> handleValidationErrors(
            MethodArgumentNotValidException ex, WebRequest request) {

        log.warn("Validation failed for request: {}", request.getDescription(false));

        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::formatFieldError)
                .collect(Collectors.toList());

        ValidationError validationError = ValidationError.builder()
                .uri(request.getDescription(false).replace("uri=", ""))
                .errors(errors)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.failure(
                        HttpStatus.BAD_REQUEST,
                        "Validation failed. Please check your input.",
                        validationError
                ));
    }

    private String formatFieldError(FieldError fieldError) {
        return String.format("%s: %s", fieldError.getField(), fieldError.getDefaultMessage());
    }

    /**
     * Handle Resource Not Found - 404 NOT FOUND
     */
    @ExceptionHandler(RecordNotFoundExciption.class)
    public ResponseEntity<ApiResponse<ErrorDetails>> handleRecordNotFound(
            RecordNotFoundExciption ex, WebRequest request) {
        
        log.warn("Resource not found: {}", ex.getMessage());

        ErrorDetails error = ErrorDetails.builder()
                .message(ex.getMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .exceptionType(ex.getClass().getSimpleName())
                .status(ex.getStatusCode())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(ex.getStatusCode())
                .body(ApiResponse.failure(ex.getStatusCode(), ex.getMessage(), error));
    }

    /**
     * Handle Conflict - 409 CONFLICT
     */
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiResponse<ErrorDetails>> handleConflict(
            ConflictException ex, WebRequest request) {
        
        log.warn("Conflict occurred: {}", ex.getMessage());

        ErrorDetails error = ErrorDetails.builder()
                .message(ex.getMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .exceptionType(ex.getClass().getSimpleName())
                .status(ex.getStatusCode())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(ex.getStatusCode())
                .body(ApiResponse.failure(ex.getStatusCode(), ex.getMessage(), error));
    }

    /**
     * Handle Unauthorized Access - 401 UNAUTHORIZED
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse<ErrorDetails>> handleUnauthorized(
            UnauthorizedException ex, WebRequest request) {
        
        log.warn("Unauthorized access attempt: {}", ex.getMessage());

        ErrorDetails error = ErrorDetails.builder()
                .message(ex.getMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .exceptionType(ex.getClass().getSimpleName())
                .status(ex.getStatusCode())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(ex.getStatusCode())
                .body(ApiResponse.failure(ex.getStatusCode(), ex.getMessage(), error));
    }

    /**
     * Handle URL Expired - 410 GONE
     */
    @ExceptionHandler(UrlExpiredException.class)
    public ResponseEntity<ApiResponse<ErrorDetails>> handleUrlExpired(
            UrlExpiredException ex, WebRequest request) {
        
        log.warn("Expired URL accessed: {}", ex.getMessage());

        ErrorDetails error = ErrorDetails.builder()
                .message(ex.getMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .exceptionType(ex.getClass().getSimpleName())
                .status(ex.getStatusCode())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(ex.getStatusCode())
                .body(ApiResponse.failure(ex.getStatusCode(), ex.getMessage(), error));
    }

    /**
     * Handle Bad Request - 400 BAD REQUEST
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<ErrorDetails>> handleBadRequest(
            BadRequestException ex, WebRequest request) {
        
        log.warn("Bad request: {}", ex.getMessage());

        ErrorDetails error = ErrorDetails.builder()
                .message(ex.getMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .exceptionType(ex.getClass().getSimpleName())
                .status(ex.getStatusCode())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(ex.getStatusCode())
                .body(ApiResponse.failure(ex.getStatusCode(), ex.getMessage(), error));
    }

    /**
     * Handle Spring Security Authentication Failures
     */
    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
    public ResponseEntity<ApiResponse<ErrorDetails>> handleAuthenticationException(
            Exception ex, WebRequest request) {
        
        log.warn("Authentication failed: {}", ex.getMessage());

        ErrorDetails error = ErrorDetails.builder()
                .message("Invalid email or password")
                .path(request.getDescription(false).replace("uri=", ""))
                .exceptionType(ex.getClass().getSimpleName())
                .status(HttpStatus.UNAUTHORIZED)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.failure(HttpStatus.UNAUTHORIZED, "Authentication failed", error));
    }

    /**
     * Handle all custom API exceptions - Fallback for ApiBaseException
     */
    @ExceptionHandler(ApiBaseException.class)
    public ResponseEntity<ApiResponse<ErrorDetails>> handleApiBaseException(
            ApiBaseException ex, WebRequest request) {
        
        log.error("API Exception occurred: {}", ex.getMessage());

        ErrorDetails error = ErrorDetails.builder()
                .message(ex.getMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .exceptionType(ex.getClass().getSimpleName())
                .status(ex.getStatusCode())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(ex.getStatusCode())
                .body(ApiResponse.failure(ex.getStatusCode(), ex.getMessage(), error));
    }

    /**
     * Catch-All for unexpected errors - 500 INTERNAL SERVER ERROR
     * This is the last resort handler for any unhandled exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<ErrorDetails>> handleGlobalException(
            Exception ex, WebRequest request) {
        
        log.error("Unexpected error occurred: ", ex);
        
        ErrorDetails error = ErrorDetails.builder()
                .message(ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred")
                .path(request.getDescription(false).replace("uri=", ""))
                .exceptionType(ex.getClass().getSimpleName())
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.failure(
                        HttpStatus.INTERNAL_SERVER_ERROR, 
                        "An unexpected error occurred. Please try again later.", 
                        error
                ));
    }
}
