package com.portfolio.dto.common;

import com.portfolio.model.enums.ReturnCodeStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** DTO for {@code RETURN-CODE-AREA} in {@code src/copybook/common/RTNCODE.cpy}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReturnCodeArea {
    /** RC-REQUEST-TYPE PIC X (I/S/G/L/A). */
    private char requestType;
    /** RC-PROGRAM-ID PIC X(8). */
    private String programId;
    /** RC-CURRENT-CODE PIC S9(4) COMP. */
    private int currentCode;
    /** RC-HIGHEST-CODE PIC S9(4) COMP. */
    private int highestCode;
    /** RC-NEW-CODE PIC S9(4) COMP. */
    private int newCode;
    private ReturnCodeStatus status;
    /** RC-MESSAGE PIC X(80). */
    private String message;
    /** RC-RESPONSE-CODE PIC S9(8) COMP. */
    private int responseCode;

    /** RC-ANALYSIS-DATA group. */
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int totalCodes;
    private int maxCode;
    private int minCode;

    /** RC-RETURN-DATA group. */
    private int returnValue;
    private int highestReturn;
    private char returnStatus;
}
