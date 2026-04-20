package com.portfolio.model.batch;

/**
 * Modernized from COBOL copybook: src/copybook/batch/BCHCON.cpy
 * Original: BATCH-CONTROL-CONSTANTS.
 *
 * <p>Exposes the BCT-* values as {@code public static final} constants grouped
 * into nested classes mirroring the original COBOL 05-level groupings.
 */
public final class BatchConstants {

    private BatchConstants() {
    }

    /** BCT-STAT-VALUES: single-character status codes for the batch controller. */
    public static final class StatusValues {
        public static final String READY = "R";
        public static final String ACTIVE = "A";
        public static final String WAITING = "W";
        public static final String DONE = "D";
        public static final String ERROR = "E";

        private StatusValues() {
        }
    }

    /** BCT-RC-THRESHOLDS: numeric severity levels used by batch return codes. */
    public static final class ReturnCodeThresholds {
        public static final int SUCCESS = 0;
        public static final int WARNING = 4;
        public static final int ERROR = 8;
        public static final int SEVERE = 12;
        public static final int CRITICAL = 16;

        private ReturnCodeThresholds() {
        }
    }

    /** BCT-CTRL-VALUES: control limits used to bound prerequisite / restart behavior. */
    public static final class ProcessControl {
        public static final int MAX_PREREQS = 10;
        public static final int MAX_RESTARTS = 3;
        public static final int WAIT_INTERVAL_SECONDS = 300;
        public static final int MAX_WAIT_TIME_SECONDS = 3600;

        private ProcessControl() {
        }
    }

    /** BCT-PROC-TYPES: short three-character process type codes. */
    public static final class ProcessTypes {
        public static final String INITIAL = "INI";
        public static final String UPDATE = "UPD";
        public static final String REPORT = "RPT";
        public static final String CLEANUP = "CLN";

        private ProcessTypes() {
        }
    }

    /** BCT-DEP-TYPES: dependency-classification codes for prerequisite jobs. */
    public static final class DependencyTypes {
        public static final String REQUIRED = "R";
        public static final String OPTIONAL = "O";
        public static final String EXCLUSIVE = "X";

        private DependencyTypes() {
        }
    }

    /** BCT-PROC-NAMES: well-known operational job names. */
    public static final class ProcessNames {
        public static final String START_OF_DAY = "STARTDAY";
        public static final String END_OF_DAY = "ENDDAY";
        public static final String EMERGENCY = "EMERGENCY";

        private ProcessNames() {
        }
    }

    /** BCT-REC-TYPES: control-file record type discriminators. */
    public static final class RecordTypes {
        public static final String CONTROL = "C";
        public static final String PROCESS = "P";
        public static final String DEPENDENCY = "D";
        public static final String HISTORY = "H";

        private RecordTypes() {
        }
    }

    /** BCT-MESSAGES: human-readable status messages emitted by the batch controller. */
    public static final class Messages {
        public static final String STARTING = "Process starting...";
        public static final String COMPLETE = "Process completed successfully";
        public static final String FAILED = "Process failed - check errors";
        public static final String WAITING = "Waiting for prerequisites";

        private Messages() {
        }
    }
}
