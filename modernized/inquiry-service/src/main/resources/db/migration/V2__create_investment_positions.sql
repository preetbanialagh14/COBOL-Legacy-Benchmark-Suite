-- Translated from src/database/db2/db2-definitions.sql (INVESTMENT_POSITIONS)
-- and src/copybook/common/POSREC.cpy (position record layout).
CREATE TABLE investment_positions (
    portfolio_id       CHAR(8)         NOT NULL,
    investment_id      CHAR(10)        NOT NULL,
    position_date      DATE            NOT NULL,
    account_no         CHAR(10)        NOT NULL,
    investment_name    VARCHAR(30),
    quantity           DECIMAL(18,4)   NOT NULL,
    cost_basis         DECIMAL(18,2)   NOT NULL,
    market_value       DECIMAL(18,2)   NOT NULL,
    currency_code      CHAR(3)         NOT NULL,
    status             CHAR(1)         NOT NULL DEFAULT 'A',
    last_maint_date    TIMESTAMP       NOT NULL,
    last_maint_user    VARCHAR(8)      NOT NULL,
    CONSTRAINT pk_investment_positions PRIMARY KEY (portfolio_id, investment_id, position_date)
);

CREATE INDEX idx_positions_account_no
    ON investment_positions (account_no);

CREATE INDEX idx_positions_date
    ON investment_positions (position_date, portfolio_id);
