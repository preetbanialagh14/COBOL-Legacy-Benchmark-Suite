package com.portfolio.inquiry.exception;

import com.portfolio.inquiry.model.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Replaces {@code ERRPROC.cbl} plus the {@code ERRHND.cpy} error-handling
 * contract. Severity mapping (from {@code ERRHAND.cpy}) is retained for
 * logging: {@code 0=SUCCESS, 4=WARNING, 8=ERROR, 12=SEVERE, 16=TERMINAL}.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    static final int SEV_SUCCESS = 0;
    static final int SEV_WARNING = 4;
    static final int SEV_ERROR = 8;
    static final int SEV_SEVERE = 12;
    static final int SEV_TERMINAL = 16;

    @ExceptionHandler(PortfolioNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(PortfolioNotFoundException ex,
                                                        HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req, SEV_WARNING, ex);
    }

    @ExceptionHandler({ConstraintViolationException.class,
            MethodArgumentNotValidException.class,
            MethodArgumentTypeMismatchException.class,
            IllegalArgumentException.class})
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception ex,
                                                          HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), req, SEV_WARNING, ex);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleDataAccess(DataAccessException ex,
                                                          HttpServletRequest req) {
        return build(HttpStatus.SERVICE_UNAVAILABLE,
                "Database unavailable", req, SEV_SEVERE, ex);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex,
                                                       HttpServletRequest req) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                "Unexpected error", req, SEV_TERMINAL, ex);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message,
                                                HttpServletRequest req, int severity,
                                                Exception ex) {
        String traceId = UUID.randomUUID().toString();
        log.warn("severity={} traceId={} status={} path={} message={}",
                severity, traceId, status.value(),
                req == null ? "-" : req.getRequestURI(), ex.getMessage(), ex);
        ErrorResponse body = new ErrorResponse(
                OffsetDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                req == null ? null : req.getRequestURI(),
                traceId
        );
        return ResponseEntity.status(status).body(body);
    }
}
