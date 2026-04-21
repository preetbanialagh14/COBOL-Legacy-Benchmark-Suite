-- Translated from src/database/db2/db2-definitions.sql (PORTFOLIO_MASTER)
-- and src/database/vsam/vsam-definitions.txt (PORTMSTR KSDS with composite key
--   PORTFOLIO_ID(8) + ACCOUNT_TYPE(2) + BRANCH_ID(2) = ACCOUNT_NO(10)).
CREATE TABLE portfolio_master (
    portfolio_id      CHAR(8)      NOT NULL,
    account_type      CHAR(2)      NOT NULL,
    branch_id         CHAR(2)      NOT NULL,
    account_no        CHAR(10)     NOT NULL,
    client_id         CHAR(10)     NOT NULL,
    portfolio_name    VARCHAR(50)  NOT NULL,
    currency_code     CHAR(3)      NOT NULL,
    risk_level        CHAR(1)      NOT NULL,
    status            CHAR(1)      NOT NULL,
    open_date         DATE         NOT NULL,
    close_date        DATE,
    last_maint_date   TIMESTAMP    NOT NULL,
    last_maint_user   VARCHAR(8)   NOT NULL,
    CONSTRAINT pk_portfolio_master PRIMARY KEY (portfolio_id),
    CONSTRAINT uq_portfolio_master_account_no UNIQUE (account_no)
);

CREATE INDEX idx_portfolio_master_client
    ON portfolio_master (client_id, status);
