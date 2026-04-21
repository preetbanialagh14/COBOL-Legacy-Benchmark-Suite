package com.clbs.reporting.exception;

import com.clbs.reporting.model.ErrorCategory;
import com.clbs.reporting.model.ErrorSeverity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

/**
 * Maps {@link ReportingException} and generic failures to HTTP responses
 * that preserve the COBOL return-code semantics:
 * <ul>
 *   <li>RC 0  (SUCCESS)  &rarr; 200 OK (never raised as exception)</li>
 *   <li>RC 4  (WARNING)  &rarr; 200 OK with {@code X-Reporting-Warning} header</li>
 *   <li>RC 8  (ERROR)    &rarr; 422 Unprocessable Entity</li>
 *   <li>RC 12 (SEVERE)   &rarr; 500 Internal Server Error</li>
 *   <li>RC 16 (TERMINAL) &rarr; 503 Service Unavailable</li>
 * </ul>
 */
@RestControllerAdvice
public class ReportingExceptionHandler {

    @ExceptionHandler(ReportingException.class)
    public ResponseEntity<ErrorResponse> handle(ReportingException ex) {
        HttpStatus status = toStatus(ex.getSeverity());
        ErrorResponse body = new ErrorResponse(
                Instant.now(),
                ex.getProgram(),
                ex.getCategory(),
                ex.getErrorCode(),
                ex.getSeverity(),
                ex.getSeverity() == null ? -1 : ex.getSeverity().getCode(),
                ex.getMessage(),
                ex.getDetails());
        ResponseEntity.BodyBuilder builder = ResponseEntity.status(status);
        if (ex.getSeverity() == ErrorSeverity.WARNING) {
            builder.header("X-Reporting-Warning", ex.getMessage() == null ? "" : ex.getMessage());
        }
        return builder.body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleBadArgument(IllegalArgumentException ex) {
        ErrorResponse body = new ErrorResponse(
                Instant.now(),
                "REPORTSVC",
                ErrorCategory.VALIDATION,
                "VL01",
                ErrorSeverity.ERROR,
                ErrorSeverity.ERROR.getCode(),
                ex.getMessage(),
                null);
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        ErrorResponse body = new ErrorResponse(
                Instant.now(),
                "REPORTSVC",
                ErrorCategory.SYSTEM,
                "SY99",
                ErrorSeverity.SEVERE,
                ErrorSeverity.SEVERE.getCode(),
                ex.getMessage() == null ? "Unexpected error" : ex.getMessage(),
                ex.getClass().getName());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    static HttpStatus toStatus(ErrorSeverity severity) {
        if (severity == null) {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return switch (severity) {
            case SUCCESS -> HttpStatus.OK;
            case WARNING -> HttpStatus.OK;
            case ERROR -> HttpStatus.UNPROCESSABLE_ENTITY;
            case SEVERE -> HttpStatus.INTERNAL_SERVER_ERROR;
            case TERMINAL -> HttpStatus.SERVICE_UNAVAILABLE;
        };
    }
}
