-- Translated from src/database/db2/ERRLOG.sql.
CREATE TABLE ERRLOG (
    ERROR_TIMESTAMP   TIMESTAMP       NOT NULL,
    PROGRAM_ID        CHAR(8)         NOT NULL,
    ERROR_TYPE        CHAR(1)         NOT NULL,
    ERROR_SEVERITY    INTEGER         NOT NULL,
    ERROR_CODE        CHAR(8)         NOT NULL,
    ERROR_MESSAGE     VARCHAR(200)    NOT NULL,
    PROCESS_DATE      DATE            NOT NULL,
    PROCESS_TIME      TIME            NOT NULL,
    USER_ID           CHAR(8)         NOT NULL,
    ADDITIONAL_INFO   VARCHAR(500),
    CONSTRAINT ERRLOG_PK PRIMARY KEY (ERROR_TIMESTAMP, PROGRAM_ID)
);

CREATE INDEX ERRLOG_IX1 ON ERRLOG (PROCESS_DATE, ERROR_SEVERITY DESC);

COMMENT ON TABLE ERRLOG IS
    'Error Logging Table - Stores application errors and warnings';
COMMENT ON COLUMN ERRLOG.ERROR_TYPE IS
    'Error Type (S=System, A=Application, D=Data)';
COMMENT ON COLUMN ERRLOG.ERROR_SEVERITY IS
    'Error Severity (1=Info, 2=Warning, 3=Error, 4=Severe)';
