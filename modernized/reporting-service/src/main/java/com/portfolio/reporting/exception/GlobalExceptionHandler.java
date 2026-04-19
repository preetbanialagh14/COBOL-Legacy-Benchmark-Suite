package com.portfolio.reporting.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ReportGenerationException.class)
    public ResponseEntity<Map<String, Object>> handleReport(ReportGenerationException ex) {
        log.error("Report generation failure (rc={})", ex.getReturnCode(), ex);
        int status = ReturnCodes.toHttpStatus(ex.getReturnCode());
        return ResponseEntity.status(status).body(body(ex.getMessage(), ex.getReturnCode(), status));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, Object>> handleDataAccess(DataAccessException ex) {
        log.error("Data access failure", ex);
        int status = ReturnCodes.toHttpStatus(ReturnCodes.ERROR);
        return ResponseEntity.status(status).body(body(ex.getMessage(), ReturnCodes.ERROR, status));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(body(ex.getMessage(), ReturnCodes.WARNING, HttpStatus.BAD_REQUEST.value()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleOther(Exception ex) {
        log.error("Unexpected failure", ex);
        int status = ReturnCodes.toHttpStatus(ReturnCodes.SEVERE);
        return ResponseEntity.status(status).body(body(ex.getMessage(), ReturnCodes.SEVERE, status));
    }

    private Map<String, Object> body(String message, int rc, int status) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("timestamp", LocalDateTime.now().toString());
        out.put("status", status);
        out.put("returnCode", rc);
        out.put("severe", rc >= ReturnCodes.SEVERE);
        out.put("message", message);
        return out;
    }
}
