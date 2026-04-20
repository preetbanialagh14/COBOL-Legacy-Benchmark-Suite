package com.portfolio.dto.common;

import com.portfolio.model.enums.HistoryActionCode;
import com.portfolio.model.enums.HistoryRecordType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** DTO for {@code HISTORY-RECORD} in {@code src/copybook/common/HISTREC.cpy}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoryRecord {
    private String portfolioId;
    private LocalDate historyDate;
    private LocalTime historyTime;
    /** HIST-SEQ-NO PIC X(04). */
    private String sequenceNo;
    private HistoryRecordType recordType;
    private HistoryActionCode actionCode;
    /** HIST-BEFORE-IMAGE PIC X(400). */
    private String beforeImage;
    /** HIST-AFTER-IMAGE PIC X(400). */
    private String afterImage;
    /** HIST-REASON-CODE PIC X(04). */
    private String reasonCode;
    private LocalDateTime processTimestamp;
    private String processUser;
}
