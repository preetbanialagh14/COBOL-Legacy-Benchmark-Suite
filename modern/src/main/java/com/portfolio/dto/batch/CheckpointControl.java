package com.portfolio.dto.batch;

import com.portfolio.model.enums.CheckpointPhase;
import com.portfolio.model.enums.CheckpointStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** DTO for {@code CHECKPOINT-CONTROL} in {@code src/copybook/batch/CKPRST.cpy}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckpointControl {
    private String programId;
    private LocalDate runDate;
    private LocalTime runTime;
    private CheckpointStatus status;
    /** CK-RECORDS-READ PIC 9(9) COMP. */
    private long recordsRead;
    private long recordsProcessed;
    private long recordsError;
    private int restartCount;
    /** CK-LAST-KEY PIC X(50). */
    private String lastKey;
    private LocalDateTime lastTime;
    private CheckpointPhase phase;
    @Builder.Default
    private List<FileStatus> fileStatuses = new ArrayList<>();
    /** CK-COMMIT-FREQ PIC 9(5) COMP VALUE 1000. */
    @Builder.Default
    private int commitFrequency = 1000;
    /** CK-MAX-ERRORS PIC 9(3) COMP VALUE 100. */
    @Builder.Default
    private int maxErrors = 100;
    /** CK-MAX-RESTARTS PIC 9(2) COMP VALUE 3. */
    @Builder.Default
    private int maxRestarts = 3;
    /** CK-RESTART-MODE PIC X(1) (N=Normal, R=Restart, C=Recover). */
    private char restartMode;

    /** Corresponds to CK-FILE-STATUS OCCURS 5 TIMES. */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FileStatus {
        private String fileName;
        /** CK-FILE-POS PIC X(50). */
        private String filePosition;
        /** CK-FILE-STATUS PIC X(2). */
        private String status;
    }
}
