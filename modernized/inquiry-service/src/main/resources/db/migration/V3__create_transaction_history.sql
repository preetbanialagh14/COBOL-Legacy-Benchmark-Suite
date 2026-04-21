-- Translated from src/database/db2/POSHIST.sql (POSHIST table, lines 25-44).
-- Matches the SELECT used by INQHIST.cbl (lines 130-135):
--   SELECT TRANS_DATE, TRANS_TYPE, TRANS_UNITS, TRANS_PRICE, TRANS_AMOUNT
--   FROM POSHIST WHERE ACCOUNT_NO = ? ORDER BY TRANS_DATE DESC
CREATE TABLE poshist (
    id                BIGSERIAL       PRIMARY KEY,
    account_no        CHAR(10)        NOT NULL,
    portfolio_id      CHAR(10)        NOT NULL,
    trans_date        DATE            NOT NULL,
    trans_time        TIME            NOT NULL,
    trans_type        CHAR(2)         NOT NULL,
    security_id       CHAR(12)        NOT NULL,
    trans_units       DECIMAL(15,4)   NOT NULL,
    trans_price       DECIMAL(15,4)   NOT NULL,
    trans_amount      DECIMAL(15,2)   NOT NULL,
    fees              DECIMAL(15,2)   NOT NULL DEFAULT 0,
    total_amount      DECIMAL(15,2)   NOT NULL,
    cost_basis        DECIMAL(15,2)   NOT NULL,
    gain_loss         DECIMAL(15,2)   NOT NULL,
    process_date      DATE            NOT NULL,
    process_time      TIME            NOT NULL,
    program_id        CHAR(8)         NOT NULL,
    user_id           CHAR(8)         NOT NULL,
    audit_timestamp   TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_poshist_account_date
    ON poshist (account_no, trans_date DESC);

CREATE INDEX idx_poshist_security_date
    ON poshist (security_id, trans_date);
