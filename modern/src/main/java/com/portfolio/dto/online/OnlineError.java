package com.portfolio.dto.online;

import com.portfolio.model.enums.ErrorAction;
import com.portfolio.model.enums.ErrorSeverity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** DTO for {@code ERROR-HANDLING} in {@code src/copybook/online/ERRHND.cpy}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OnlineError {
    /** ERR-PROGRAM PIC X(8). */
    private String program;
    /** ERR-PARAGRAPH PIC X(30). */
    private String paragraph;
    /** ERR-SQLCODE PIC S9(9) COMP. */
    private int sqlCode;
    /** ERR-CICS-RESP PIC S9(8) COMP. */
    private int cicsResponse;
    /** ERR-CICS-RESP2 PIC S9(8) COMP. */
    private int cicsResponse2;
    private ErrorSeverity severity;
    /** ERR-MESSAGE PIC X(80). */
    private String message;
    private ErrorAction action;
    /** ERR-TRACE-ID PIC X(16). */
    private String traceId;
    private LocalDateTime timestamp;
}
