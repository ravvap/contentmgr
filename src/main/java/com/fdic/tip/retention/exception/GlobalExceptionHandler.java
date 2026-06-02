package com.fdic.tip.retention.exception;

import com.fdic.tip.retention.dto.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.postgresql.util.PSQLException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Centralised error handling (TDD §6.5).
 *
 * Key mappings from the requirements (AC-3):
 *   SQLSTATE 23503 → HTTP 422  (sub-category does not exist)
 *   SQLSTATE 23514 → HTTP 422  (sub-category or parent category inactive)
 *   SQLSTATE 23502 → HTTP 422  (null effective sub-category for Pattern B)
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /* ------------------------------------------------------------------ */
    /* Bean-validation errors → 400                                        */
    /* ------------------------------------------------------------------ */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest req) {

        List<ErrorResponse.FieldError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> ErrorResponse.FieldError.builder()
                        .field(fe.getField())
                        .message(fe.getDefaultMessage())
                        .build())
                .collect(Collectors.toList());

        return build(HttpStatus.BAD_REQUEST, "Validation failed", req.getRequestURI(), fieldErrors);
    }

    /* ------------------------------------------------------------------ */
    /* DB trigger constraint violations → 422                              */
    /* ------------------------------------------------------------------ */
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(
            org.springframework.dao.DataIntegrityViolationException ex, HttpServletRequest req) {

        // Unwrap the underlying PSQLException to read SQLSTATE
        Throwable cause = ex.getCause();
        if (cause instanceof PSQLException psql) {
            String sqlState = psql.getSQLState();
            if ("23503".equals(sqlState) || "23514".equals(sqlState) || "23502".equals(sqlState)) {
                // Map trigger error messages to a clean body
                String message = psql.getServerErrorMessage() != null
                        ? psql.getServerErrorMessage().getMessage()
                        : psql.getMessage();
                return build(HttpStatus.UNPROCESSABLE_ENTITY, message, req.getRequestURI(), null);
            }
        }
        log.error("DataIntegrityViolationException", ex);
        return build(HttpStatus.UNPROCESSABLE_ENTITY, "Data integrity violation", req.getRequestURI(), null);
    }

    /* ------------------------------------------------------------------ */
    /* Application-level 404                                               */
    /* ------------------------------------------------------------------ */
    @ExceptionHandler({ResourceNotFoundException.class, SubCategoryNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req.getRequestURI(), null);
    }

    /* ------------------------------------------------------------------ */
    /* Allowlist rejection → 403                                           */
    /* ------------------------------------------------------------------ */
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ErrorResponse> handleForbidden(ForbiddenException ex, HttpServletRequest req) {
        return build(HttpStatus.FORBIDDEN, ex.getMessage(), req.getRequestURI(), null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest req) {
        return build(HttpStatus.FORBIDDEN, "Access denied", req.getRequestURI(), null);
    }

    /* ------------------------------------------------------------------ */
    /* Duplicate code → 409                                                */
    /* ------------------------------------------------------------------ */
    @ExceptionHandler(DuplicateCodeException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateCodeException ex, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), req.getRequestURI(), null);
    }

    /* ------------------------------------------------------------------ */
    /* Catch-all → 500                                                     */
    /* ------------------------------------------------------------------ */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex, HttpServletRequest req) {
        log.error("Unhandled exception on {}", req.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", req.getRequestURI(), null);
    }

    /* ------------------------------------------------------------------ */
    private ResponseEntity<ErrorResponse> build(
            HttpStatus status, String message, String path,
            List<ErrorResponse.FieldError> fieldErrors) {

        ErrorResponse body = ErrorResponse.builder()
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(path)
                .timestamp(OffsetDateTime.now())
                .fieldErrors(fieldErrors)
                .build();
        return ResponseEntity.status(status).body(body);
    }
}
