package com.portfolio.model.batch;

import com.portfolio.model.enums.ProcessFrequency;
import com.portfolio.model.enums.ProcessType;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Modernized from COBOL copybook: src/copybook/batch/PRCSEQ.cpy
 * Original: PROCESS-SEQUENCE-RECORD.
 *
 * <p>{@code activeDays} has length 7 (Monday..Sunday) mirroring the PSR-ACTIVE-DAYS
 * 7-character flag string. {@code startTime} and {@code maxTime} are 4-digit integer
 * fields in the original copybook (e.g. HHMM / elapsed minutes respectively).
 */
public record ProcessSequence(
        String processId,
        int version,
        String description,
        ProcessType type,
        ProcessFrequency frequency,
        int startTime,
        int maxTime,
        List<ProcessDependency> dependencies,
        String programName,
        String parameters,
        int maxReturnCode,
        boolean restartable,
        boolean[] activeDays,
        boolean monthEnd,
        boolean runOnHoliday,
        String recoveryProgram,
        String recoveryParameters,
        int errorLimit,
        LocalDate createDate,
        String createUser,
        LocalDate updateDate,
        String updateUser) {

    public ProcessSequence {
        dependencies = dependencies == null
                ? List.of()
                : Collections.unmodifiableList(List.copyOf(dependencies));
        if (activeDays == null) {
            activeDays = new boolean[7];
        } else if (activeDays.length != 7) {
            throw new IllegalArgumentException("activeDays must have length 7 (Mon-Sun)");
        } else {
            activeDays = activeDays.clone();
        }
    }

    @Override
    public boolean[] activeDays() {
        return activeDays.clone();
    }
}
