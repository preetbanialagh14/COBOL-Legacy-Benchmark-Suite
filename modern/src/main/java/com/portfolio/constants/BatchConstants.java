package com.portfolio.constants;

/** Batch control constants from {@code src/copybook/batch/BCHCON.cpy}. */
public final class BatchConstants {
    public static final int MAX_PREREQUISITES = 10;
    public static final int MAX_RESTARTS = 3;
    public static final int WAIT_INTERVAL_SECONDS = 300;
    public static final int MAX_WAIT_TIME_SECONDS = 3600;

    public static final String PROCESS_START_OF_DAY = "STARTDAY";
    public static final String PROCESS_END_OF_DAY = "ENDDAY";
    public static final String PROCESS_EMERGENCY = "EMERGENCY";

    public static final String RECORD_TYPE_CONTROL = "C";
    public static final String RECORD_TYPE_PROCESS = "P";
    public static final String RECORD_TYPE_DEPEND = "D";
    public static final String RECORD_TYPE_HISTORY = "H";

    public static final String MSG_STARTING = "Process starting...";
    public static final String MSG_COMPLETE = "Process completed successfully";
    public static final String MSG_FAILED = "Process failed - check errors";
    public static final String MSG_WAITING = "Waiting for prerequisites";

    private BatchConstants() {
    }
}
