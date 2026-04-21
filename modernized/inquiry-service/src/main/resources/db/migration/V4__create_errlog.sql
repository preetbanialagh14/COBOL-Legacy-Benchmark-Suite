-- Translated from src/database/db2/ERRLOG.sql (lines 15-26) and
-- src/programs/online/ERRHNDL.cbl (ERRLOG row layout, lines 22-31).
-- Uses a surrogate PK to avoid the DB2 (TIMESTAMP, PROGRAM_ID) collision
-- risk when multiple errors are logged from the same program in the same
-- millisecond.
CREATE TABLE errlog (
    id                BIGSERIAL       PRIMARY KEY,
    error_timestamp   TIMESTAMP       NOT NULL,
    program_id        VARCHAR(32)     NOT NULL,
    paragraph         VARCHAR(50),
    sqlcode           INTEGER,
    cics_resp         INTEGER,
    severity          CHAR(1)         NOT NULL,
    message           VARCHAR(500)    NOT NULL,
    trace_id          VARCHAR(64)     NOT NULL,
    process_date      DATE            NOT NULL,
    process_time      TIME            NOT NULL,
    user_id           VARCHAR(64),
    additional_info   VARCHAR(500)
);

CREATE INDEX idx_errlog_timestamp_program
    ON errlog (error_timestamp, program_id);

CREATE INDEX idx_errlog_trace
    ON errlog (trace_id);

CREATE INDEX idx_errlog_process_severity
    ON errlog (process_date, severity);
