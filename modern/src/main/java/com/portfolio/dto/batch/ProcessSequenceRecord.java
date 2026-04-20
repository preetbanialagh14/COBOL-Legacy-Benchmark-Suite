package com.portfolio.dto.batch;

import com.portfolio.model.enums.ProcessFrequency;
import com.portfolio.model.enums.ProcessSequenceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** DTO for {@code PROCESS-SEQUENCE-RECORD} in {@code src/copybook/batch/PRCSEQ.cpy}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessSequenceRecord {
    private String processId;
    /** PSR-VERSION PIC 9(2). */
    private int version;
    /** PSR-DESCRIPTION PIC X(30). */
    private String description;
    private ProcessSequenceType type;

    private ProcessFrequency frequency;
    /** PSR-START-TIME PIC 9(4) (HHMM). */
    private int startTime;
    /** PSR-MAX-TIME PIC 9(4). */
    private int maxTime;

    @Builder.Default
    private List<Dependency> dependencies = new ArrayList<>();

    private String program;
    /** PSR-PARM PIC X(50). */
    private String parm;
    private int maxReturnCode;
    /** Derived from PSR-RESTART Y/N. */
    private boolean restartable;

    /** PSR-ACTIVE-DAYS PIC X(7) (e.g. 'YYYYYNN'). */
    private String activeDays;
    /** PSR-MONTH-END PIC X(1). */
    private boolean monthEnd;
    /** PSR-HOLIDAY-RUN PIC X(1) (Y=run on holidays, N=skip). */
    private boolean holidayRun;

    private String recoveryProgram;
    private String recoveryParm;
    /** PSR-ERROR-LIMIT PIC 9(4) COMP. */
    private int errorLimit;

    private LocalDate createDate;
    private String createUser;
    private LocalDate updateDate;
    private String updateUser;

    /** Corresponds to PSR-DEP-ENTRY OCCURS 10 TIMES. */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Dependency {
        /** PSR-DEP-ID PIC X(8). */
        private String id;
        /** Derived from PSR-DEP-HARD ('H') / PSR-DEP-SOFT ('S'). */
        private DepType type;
        /** PSR-DEP-RC PIC S9(4) COMP. */
        private int maxReturnCode;

        public enum DepType {
            HARD, SOFT
        }
    }
}
