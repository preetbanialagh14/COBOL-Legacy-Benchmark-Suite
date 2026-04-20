package com.portfolio.dto.batch;

import com.portfolio.model.enums.BatchStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** DTO for {@code BATCH-CONTROL-RECORD} in {@code src/copybook/batch/BCHCTL.cpy}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchControlRecord {
    private String jobName;
    private LocalDate processDate;
    /** BCT-SEQUENCE-NO PIC 9(4). */
    private int sequenceNo;
    private BatchStatus status;
    private String stepName;
    private String programName;
    private LocalTime startTime;
    private LocalTime endTime;
    @Builder.Default
    private List<PrerequisiteJob> prerequisites = new ArrayList<>();
    /** BCT-RETURN-CODE PIC S9(4) COMP. */
    private int returnCode;
    /** BCT-ERROR-DESC PIC X(80). */
    private String errorDescription;
    /** BCT-RESTART-COUNT PIC 9(2) COMP. */
    private int restartCount;
    private LocalDateTime attemptTimestamp;
    private LocalDateTime completeTimestamp;

    /** Corresponds to BCT-PREREQ-JOBS OCCURS 10 TIMES. */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PrerequisiteJob {
        /** BCT-PREREQ-NAME PIC X(8). */
        private String name;
        /** BCT-PREREQ-SEQ PIC 9(4). */
        private int sequence;
        /** BCT-PREREQ-RC PIC S9(4) COMP. */
        private int returnCode;
    }
}
