-- =====================================================================
-- Flyway migration V1: Create reporting tables.
--
-- Tables are translated from the following COBOL copybooks & DB2 DDL:
--   POSREC.cpy     -> positions
--   TRNREC.cpy     -> transactions
--   AUDITLOG.cpy   -> audit_log
--   ERRHAND.cpy    -> error_log
--   BCHCTL.cpy     -> batch_statistics
--   DB2STAT.cbl    -> db2_statistics
--   POSHIST.sql    -> position_history (quarterly range-partitioned)
--
-- COMP-3 packed-decimal fields are preserved as DECIMAL so BigDecimal
-- calculations in the application layer round-trip without precision loss.
-- =====================================================================

CREATE TABLE positions (
    portfolio_id    VARCHAR(8)      NOT NULL,
    position_date   DATE            NOT NULL,
    investment_id   VARCHAR(10)     NOT NULL,
    description     VARCHAR(30),
    quantity        DECIMAL(15, 4)  NOT NULL,
    cost_basis      DECIMAL(15, 2)  NOT NULL,
    market_value    DECIMAL(15, 2)  NOT NULL,
    previous_value  DECIMAL(15, 2),
    currency        VARCHAR(3),
    status          VARCHAR(1)      NOT NULL,
    last_maint_date TIMESTAMP,
    last_maint_user VARCHAR(8),
    PRIMARY KEY (portfolio_id, position_date, investment_id)
);
CREATE INDEX idx_positions_status ON positions(status);
CREATE INDEX idx_positions_portfolio ON positions(portfolio_id);

CREATE TABLE transactions (
    trans_date      DATE            NOT NULL,
    trans_time      TIME            NOT NULL,
    portfolio_id    VARCHAR(8)      NOT NULL,
    sequence_no     VARCHAR(6)      NOT NULL,
    investment_id   VARCHAR(10),
    trans_type      VARCHAR(2)      NOT NULL,
    quantity        DECIMAL(15, 4)  NOT NULL,
    price           DECIMAL(15, 4)  NOT NULL,
    amount          DECIMAL(15, 2)  NOT NULL,
    currency        VARCHAR(3),
    status          VARCHAR(1)      NOT NULL,
    process_date    TIMESTAMP,
    process_user    VARCHAR(8),
    PRIMARY KEY (trans_date, trans_time, portfolio_id, sequence_no)
);
CREATE INDEX idx_transactions_portfolio ON transactions(portfolio_id);
CREATE INDEX idx_transactions_type ON transactions(trans_type);

CREATE TABLE audit_log (
    id              BIGSERIAL PRIMARY KEY,
    timestamp       TIMESTAMP       NOT NULL,
    system_id       VARCHAR(8),
    user_id         VARCHAR(8),
    program         VARCHAR(8),
    terminal        VARCHAR(8),
    audit_type      VARCHAR(4)      NOT NULL,
    action          VARCHAR(8)      NOT NULL,
    status          VARCHAR(4)      NOT NULL,
    portfolio_id    VARCHAR(8),
    account_no      VARCHAR(10),
    before_image    TEXT,
    after_image     TEXT,
    message         TEXT
);
CREATE INDEX idx_audit_timestamp ON audit_log(timestamp);
CREATE INDEX idx_audit_type_status ON audit_log(audit_type, status);

CREATE TABLE error_log (
    id              BIGSERIAL PRIMARY KEY,
    timestamp       TIMESTAMP       NOT NULL,
    program         VARCHAR(8),
    category        VARCHAR(2),
    error_code      VARCHAR(4),
    severity        INTEGER,
    error_text      TEXT,
    error_details   TEXT
);
CREATE INDEX idx_error_timestamp ON error_log(timestamp);
CREATE INDEX idx_error_program_severity ON error_log(program, severity);

CREATE TABLE batch_statistics (
    job_name        VARCHAR(8)  NOT NULL,
    process_date    DATE        NOT NULL,
    sequence_no     INTEGER     NOT NULL,
    status          VARCHAR(1),
    program_name    VARCHAR(8),
    start_time      TIMESTAMP,
    end_time        TIMESTAMP,
    return_code     INTEGER,
    restart_count   INTEGER,
    PRIMARY KEY (job_name, process_date, sequence_no)
);

CREATE TABLE db2_statistics (
    program_id      VARCHAR(8)      NOT NULL,
    start_time      TIMESTAMP       NOT NULL,
    end_time        TIMESTAMP,
    rows_read       INTEGER DEFAULT 0,
    rows_inserted   INTEGER DEFAULT 0,
    rows_updated    INTEGER DEFAULT 0,
    rows_deleted    INTEGER DEFAULT 0,
    commits         INTEGER DEFAULT 0,
    rollbacks       INTEGER DEFAULT 0,
    cpu_time        DECIMAL(11, 2),
    elapsed_time    DECIMAL(11, 2),
    PRIMARY KEY (program_id, start_time)
);

-- Preserve the quarterly partitioning strategy from POSHIST.sql.
CREATE TABLE position_history (
    account_no      VARCHAR(8)      NOT NULL,
    portfolio_id    VARCHAR(10)     NOT NULL,
    trans_date      DATE            NOT NULL,
    trans_time      TIME            NOT NULL,
    trans_type      VARCHAR(2)      NOT NULL,
    security_id     VARCHAR(12)     NOT NULL,
    quantity        DECIMAL(15, 3)  NOT NULL,
    price           DECIMAL(15, 3)  NOT NULL,
    amount          DECIMAL(15, 2)  NOT NULL,
    fees            DECIMAL(15, 2)  DEFAULT 0,
    total_amount    DECIMAL(15, 2)  NOT NULL,
    cost_basis      DECIMAL(15, 2)  NOT NULL,
    gain_loss       DECIMAL(15, 2)  NOT NULL,
    process_date    DATE            NOT NULL,
    process_time    TIME            NOT NULL,
    program_id      VARCHAR(8)      NOT NULL,
    user_id         VARCHAR(8)      NOT NULL,
    audit_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (account_no, portfolio_id, trans_date, trans_time)
) PARTITION BY RANGE (trans_date);

CREATE TABLE position_history_2024q1 PARTITION OF position_history
    FOR VALUES FROM ('2024-01-01') TO ('2024-04-01');
CREATE TABLE position_history_2024q2 PARTITION OF position_history
    FOR VALUES FROM ('2024-04-01') TO ('2024-07-01');
CREATE TABLE position_history_2024q3 PARTITION OF position_history
    FOR VALUES FROM ('2024-07-01') TO ('2024-10-01');
CREATE TABLE position_history_2024q4 PARTITION OF position_history
    FOR VALUES FROM ('2024-10-01') TO ('2025-01-01');

CREATE INDEX idx_poshist_security_date ON position_history(security_id, trans_date);
CREATE INDEX idx_poshist_process ON position_history(process_date, program_id);
