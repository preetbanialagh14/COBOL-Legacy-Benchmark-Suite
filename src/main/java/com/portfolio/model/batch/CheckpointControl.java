package com.portfolio.model.batch;

import com.portfolio.model.enums.CheckpointPhase;
import com.portfolio.model.enums.CheckpointStatus;
import com.portfolio.model.enums.RestartMode;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

/**
 * Modernized from COBOL copybook: src/copybook/batch/CKPRST.cpy
 * Original: CHECKPOINT-CONTROL (program-level checkpoint / restart state).
 */
public record CheckpointControl(
        String programId,
        LocalDate runDate,
        LocalTime runTime,
        CheckpointStatus status,
        long recordsRead,
        long recordsProcessed,
        long recordsInError,
        int restartCount,
        String lastKey,
        Instant lastCheckpointTime,
        CheckpointPhase phase,
        List<FileCheckpoint> fileStatuses,
        int commitFrequency,
        int maxErrors,
        int maxRestarts,
        RestartMode restartMode) {

    public static final int DEFAULT_COMMIT_FREQUENCY = 1000;
    public static final int DEFAULT_MAX_ERRORS = 100;
    public static final int DEFAULT_MAX_RESTARTS = 3;

    public CheckpointControl {
        fileStatuses = fileStatuses == null
                ? List.of()
                : Collections.unmodifiableList(List.copyOf(fileStatuses));
    }
}
