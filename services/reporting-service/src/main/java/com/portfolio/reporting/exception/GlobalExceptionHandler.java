package com.portfolio.reporting.exception;

import com.portfolio.reporting.util.ReturnCodeTracker;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Maps exceptions to HTTP responses using the COBOL return-code semantics
 * defined in {@code ERRHAND.cpy}:
 *
 * <pre>
 *   0  -> HTTP 200 (Success)
 *   4  -> HTTP 200 with an X-Return-Code-Status: WARNING header
 *   8  -> HTTP 500 (Error)
 *   12 -> HTTP 500 (Severe)  -- what the COBOL report programs set
 *   16 -> HTTP 503 (Terminal)
 * </pre>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    public static final String HEADER_RETURN_CODE = "X-Return-Code";
    public static final String HEADER_RETURN_STATUS = "X-Return-Code-Status";

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(
            IllegalArgumentException ex) {
        return build(HttpStatus.BAD_REQUEST, ReturnCodeTracker.RC_WARNING,
                ex.getMessage());
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<Map<String, Object>> handleBindFailure(Exception ex) {
        return build(HttpStatus.BAD_REQUEST, ReturnCodeTracker.RC_WARNING,
                ex.getMessage());
    }

    @ExceptionHandler(ReportGenerationException.class)
    public ResponseEntity<Map<String, Object>> handleReportGen(ReportGenerationException ex) {
        HttpStatus status = ex.getReturnCode() >= ReturnCodeTracker.RC_TERMINAL
                ? HttpStatus.SERVICE_UNAVAILABLE
                : HttpStatus.INTERNAL_SERVER_ERROR;
        return build(status, ex.getReturnCode(), ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleFallback(Exception ex) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                ReturnCodeTracker.RC_SEVERE,
                ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage());
    }

    private ResponseEntity<Map<String, Object>> build(HttpStatus status,
                                                       int returnCode,
                                                       String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("returnCode", returnCode);
        body.put("returnStatus", ReturnCodeTracker.Status.fromCode(returnCode).name());
        body.put("message", message);
        return ResponseEntity.status(status)
                .header(HEADER_RETURN_CODE, String.valueOf(returnCode))
                .header(HEADER_RETURN_STATUS,
                        ReturnCodeTracker.Status.fromCode(returnCode).name())
                .body(body);
    }
}
