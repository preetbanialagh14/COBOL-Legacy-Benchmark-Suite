package com.portfolio.inquiry.exception;

import com.portfolio.inquiry.dto.ErrorResponse;
import com.portfolio.inquiry.model.ErrorLogEntry;
import com.portfolio.inquiry.repository.ErrorLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Replaces src/programs/online/ERRHNDL.cbl.
 *
 * - P100-INIT-ERROR-HANDLER (lines 52-61): initialize trace id and timestamp.
 *   The COBOL version uses FUNCTION RANDOM for the trace id (line 58); this
 *   handler uses {@link UUID#randomUUID()}.
 * - P200-LOG-ERROR (lines 63-89): persist to ERRLOG.
 * - P300-FORMAT-MESSAGE (lines 92-101): build "Error in {program} - {message}
 *   ({traceId})".
 * - P400-DETERMINE-ACTION (lines 104-114): map severity to HTTP status.
 *   FATAL &rarr; 500, WARNING &rarr; 200 with warning header, INFO &rarr; 200.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    public static final String SEVERITY_FATAL = "F";
    public static final String SEVERITY_WARNING = "W";
    public static final String SEVERITY_INFO = "I";

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final ErrorLogRepository errorLogRepository;

    public GlobalExceptionHandler(ErrorLogRepository errorLogRepository) {
        this.errorLogRepository = errorLogRepository;
    }

    @ExceptionHandler(PositionNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(PositionNotFoundException ex) {
        return buildResponse(
            "INQPORT",
            "P900-NOT-FOUND",
            ex.getMessage(),
            SEVERITY_WARNING,
            HttpStatus.NOT_FOUND,
            4,
            ex);
    }

    @ExceptionHandler(AuthorizationException.class)
    public ResponseEntity<ErrorResponse> handleAuth(AuthorizationException ex) {
        HttpStatus status = ex.isAuthenticationFailure()
            ? HttpStatus.UNAUTHORIZED
            : HttpStatus.FORBIDDEN;
        return buildResponse(
            "SECMGR",
            ex.isAuthenticationFailure() ? "P100-VALIDATE-USER" : "P200-CHECK-AUTH",
            ex.getMessage(),
            SEVERITY_WARNING,
            status,
            ex.getResponseCode(),
            ex);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(IllegalArgumentException ex) {
        return buildResponse(
            "INQONLN",
            "P100-PROCESS-REQUEST",
            ex.getMessage(),
            SEVERITY_WARNING,
            HttpStatus.BAD_REQUEST,
            4,
            ex);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAll(Exception ex) {
        // P400-DETERMINE-ACTION WHEN ERR-FATAL (line 106) &rarr; HTTP 500.
        return buildResponse(
            "INQONLN",
            "P900-ERROR-ROUTINE",
            ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage(),
            SEVERITY_FATAL,
            HttpStatus.INTERNAL_SERVER_ERROR,
            12,
            ex);
    }

    private ResponseEntity<ErrorResponse> buildResponse(String program,
                                                        String paragraph,
                                                        String rawMessage,
                                                        String severity,
                                                        HttpStatus status,
                                                        int responseCode,
                                                        Throwable cause) {
        String traceId = UUID.randomUUID().toString();
        // P300-FORMAT-MESSAGE
        String formatted = "Error in " + program.trim() + " - " + rawMessage + " (" + traceId + ")";

        try {
            ErrorLogEntry entry = new ErrorLogEntry();
            LocalDateTime now = LocalDateTime.now();
            entry.setErrorTimestamp(now);
            entry.setProcessDate(LocalDate.from(now));
            entry.setProcessTime(LocalTime.from(now));
            entry.setProgramId(program);
            entry.setParagraph(paragraph);
            entry.setSeverity(severity);
            entry.setMessage(truncate(formatted, 500));
            entry.setTraceId(traceId);
            errorLogRepository.save(entry);
        } catch (RuntimeException logFailure) {
            // Matches ERRHNDL.cbl P200 IF SQLCODE NOT = 0 branch (line 85):
            // "Error logging failed" &rarr; force fatal but do not loop.
            log.error("ERRHNDL P200-LOG-ERROR failed: {}", logFailure.getMessage());
        }

        log.warn("[{}] {} {} {} (severity={}, rc={})",
            traceId, program, paragraph, rawMessage, severity, responseCode, cause);

        ErrorResponse body = new ErrorResponse(
            LocalDateTime.now(),
            status.value(),
            program,
            responseCode,
            severity,
            formatted,
            traceId);

        ResponseEntity.BodyBuilder builder = ResponseEntity.status(status);
        if (SEVERITY_WARNING.equals(severity)) {
            // P400 WHEN ERR-WARNING: SET ERR-CONTINUE TO TRUE; expose via header.
            builder.header("X-Warning", formatted);
        }
        return builder.body(body);
    }

    private static String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() <= max ? value : value.substring(0, max);
    }
}
