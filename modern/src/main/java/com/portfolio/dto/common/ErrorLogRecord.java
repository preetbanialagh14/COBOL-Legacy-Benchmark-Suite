package com.portfolio.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** DTO for {@code ERRLOG-RECORD} in {@code src/copybook/db2/DBTBLS.cpy}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorLogRecord {
    private LocalDateTime errorTimestamp;
    private String programId;
    /** EL-ERROR-TYPE PIC X(1) (S=System, A=Application, D=Data). */
    private char errorType;
    /** EL-ERROR-SEVERITY PIC S9(4) COMP (1=Info, 2=Warn, 3=Error, 4=Severe). */
    private int errorSeverity;
    /** EL-ERROR-CODE PIC X(8). */
    private String errorCode;
    /** EL-ERROR-MESSAGE PIC X(200). */
    private String errorMessage;
    private LocalDate processDate;
    private LocalTime processTime;
    private String userId;
    /** EL-ADDITIONAL-INFO PIC X(500). */
    private String additionalInfo;
}
