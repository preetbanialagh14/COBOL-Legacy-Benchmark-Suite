-- AUTHFILE referenced by src/programs/online/SECMGR.cbl (lines 79-86).
CREATE TABLE authfile (
    id             BIGSERIAL     PRIMARY KEY,
    user_id        VARCHAR(64)   NOT NULL,
    resource       VARCHAR(64)   NOT NULL,
    access_type    VARCHAR(16)   NOT NULL,
    granted        BOOLEAN       NOT NULL DEFAULT TRUE,
    created_date   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_authfile UNIQUE (user_id, resource, access_type)
);

CREATE INDEX idx_authfile_user_resource
    ON authfile (user_id, resource);

-- AUDITLOG referenced by src/programs/online/SECMGR.cbl (lines 117-125).
CREATE TABLE auditlog (
    id             BIGSERIAL     PRIMARY KEY,
    event_time     TIMESTAMP     NOT NULL,
    user_id        VARCHAR(64)   NOT NULL,
    terminal_id    VARCHAR(16),
    trans_id       VARCHAR(16),
    program        VARCHAR(32),
    access_type    VARCHAR(16),
    outcome        CHAR(1)       NOT NULL DEFAULT 'S',
    detail         VARCHAR(500)
);

CREATE INDEX idx_auditlog_user_time
    ON auditlog (user_id, event_time);
