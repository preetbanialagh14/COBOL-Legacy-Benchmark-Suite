package com.portfolio.model.common;

/**
 * Modernized from COBOL copybook: src/copybook/db2/DBPROC.cpy
 * Original: DB2-ERROR-HANDLING retry configuration and connection target.
 */
public final class Db2Config {

    /** DB2-MAX-RETRIES: number of attempts before giving up on a transient DB2 error. */
    public static final int MAX_RETRIES = 3;

    /** DB2-RETRY-WAIT: milliseconds to wait between retry attempts. */
    public static final int RETRY_WAIT_MS = 100;

    /** Target database name from the legacy {@code CONNECT TO} statement. */
    public static final String DB_NAME = "POSMVP";

    private Db2Config() {
    }
}
