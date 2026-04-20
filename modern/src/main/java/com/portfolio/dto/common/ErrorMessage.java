package com.portfolio.dto.common;

import com.portfolio.model.enums.ErrorCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/** DTO for {@code ERR-MESSAGE} in {@code src/copybook/common/ERRHAND.cpy}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorMessage {
    private LocalDate errorDate;
    private LocalTime errorTime;
    /** ERR-PROGRAM PIC X(8). */
    private String program;
    private ErrorCategory category;
    /** ERR-CODE PIC X(4). */
    private String code;
    /** ERR-SEVERITY PIC S9(4) COMP. */
    private int severity;
    /** ERR-TEXT PIC X(80). */
    private String text;
    /** ERR-DETAILS PIC X(256). */
    private String details;
}
