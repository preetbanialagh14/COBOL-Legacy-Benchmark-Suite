package com.portfolio.model.batch;

import com.portfolio.model.enums.BatchStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

/**
 * Modernized from COBOL copybook: src/copybook/batch/BCHCTL.cpy
 * Original: BATCH-CONTROL-RECORD (job-level control and sequencing).
 */
public record BatchControlRecord(
        String jobName,
        LocalDate processDate,
        int sequenceNumber,
        BatchStatus status,
        String stepName,
        String programName,
        LocalTime startTime,
        LocalTime endTime,
        List<PrerequisiteJob> prerequisites,
        int returnCode,
        String errorDescription,
        int restartCount,
        Instant attemptTimestamp,
        Instant completeTimestamp) {

    public BatchControlRecord {
        prerequisites = prerequisites == null
                ? List.of()
                : Collections.unmodifiableList(List.copyOf(prerequisites));
    }
}
