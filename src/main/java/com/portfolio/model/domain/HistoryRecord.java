package com.portfolio.model.domain;

import com.portfolio.model.enums.HistoryActionCode;
import com.portfolio.model.enums.HistoryRecordType;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Modernized from COBOL copybook: src/copybook/common/HISTREC.cpy
 * Original: HISTORY-RECORD.
 *
 * <p>The {@code beforeImage} and {@code afterImage} fields carry the raw 400-character
 * record images captured in the legacy system. Future iterations may migrate these to
 * structured JSON payloads.
 */
public record HistoryRecord(
        String portfolioId,
        LocalDate historyDate,
        LocalTime historyTime,
        String sequenceNumber,
        HistoryRecordType recordType,
        HistoryActionCode actionCode,
        String beforeImage,
        String afterImage,
        String reasonCode,
        Instant processTimestamp,
        String processUser) {
}
