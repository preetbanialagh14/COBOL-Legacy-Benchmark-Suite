# COBOL → Java Mapping

This document traces every COBOL copybook / DB2 table used by the legacy
portfolio system to its modernized Java/Spring Boot counterpart. It is the
canonical reference for the rest of the modernization effort.

## 1. Enums (from 88-level conditions)

| COBOL Copybook | 88-level group | Java Enum |
|---|---|---|
| `common/TRNREC.cpy` | `TRN-TYPE-*` | `com.portfolio.model.enums.TransactionType` |
| `common/TRNREC.cpy` | `TRN-STATUS-*` | `com.portfolio.model.enums.TransactionStatus` |
| `common/POSREC.cpy` | `POS-STATUS-*` | `com.portfolio.model.enums.PositionStatus` |
| `common/PORTFLIO.cpy` | `PORT-ACTIVE/CLOSED/SUSPENDED` | `com.portfolio.model.enums.PortfolioStatus` |
| `common/PORTFLIO.cpy` | `PORT-INDIVIDUAL/CORPORATE/TRUST` | `com.portfolio.model.enums.ClientType` |
| `common/HISTREC.cpy` | `HIST-TYPE-*` | `com.portfolio.model.enums.HistoryRecordType` |
| `common/HISTREC.cpy` | `HIST-ACTION-*` | `com.portfolio.model.enums.HistoryActionCode` |
| `common/AUDITLOG.cpy` | `AUD-TRANSACTION/USER-ACTION/SYSTEM-EVENT` | `com.portfolio.model.enums.AuditType` |
| `common/AUDITLOG.cpy` | `AUD-CREATE/UPDATE/DELETE/...` | `com.portfolio.model.enums.AuditAction` |
| `common/AUDITLOG.cpy` | `AUD-SUCCESS/FAILURE/WARNING` | `com.portfolio.model.enums.AuditStatus` |
| `common/ERRHAND.cpy` | `ERR-CAT-*` | `com.portfolio.model.enums.ErrorCategory` |
| `common/RETHND.cpy` | `ERR-VALIDATION/PROC/DB/FILE/SECURITY` | `com.portfolio.model.enums.ErrorType` |
| `common/RETHND.cpy` | `ACTION-CONTINUE/ABORT/RETRY` | `com.portfolio.model.enums.ReturnAction` |
| `common/RTNCODE.cpy` | `RC-STATUS-*` | `com.portfolio.model.enums.ReturnCodeStatus` |
| `batch/BCHCTL.cpy` + `batch/BCHCON.cpy` | `BCT-STATUS-*` / `BCT-STAT-*` | `com.portfolio.model.enums.BatchStatus` |
| `batch/BCHCON.cpy` | `BCT-TYPE-*` | `com.portfolio.model.enums.BatchProcessType` |
| `batch/BCHCON.cpy` | `BCT-DEP-*` | `com.portfolio.model.enums.DependencyType` |
| `batch/CKPRST.cpy` | `CK-*` status | `com.portfolio.model.enums.CheckpointStatus` |
| `batch/CKPRST.cpy` | `CK-PHASE-*` | `com.portfolio.model.enums.CheckpointPhase` |
| `batch/PRCSEQ.cpy` | `PSR-TYPE-*` | `com.portfolio.model.enums.ProcessSequenceType` |
| `batch/PRCSEQ.cpy` | `PSR-DAILY/WEEKLY/MONTHLY` | `com.portfolio.model.enums.ProcessFrequency` |
| `online/INQCOM.cpy` | `INQCOM-*` functions | `com.portfolio.model.enums.OnlineFunction` |
| `online/DB2REQ.cpy` | `DB2-CONNECT/DISCONNECT/STATUS` | `com.portfolio.model.enums.Db2RequestType` |
| `online/ERRHND.cpy` | `ERR-FATAL/WARNING/INFO` | `com.portfolio.model.enums.ErrorSeverity` |
| `online/ERRHND.cpy` | `ERR-RETURN/CONTINUE/ABEND` | `com.portfolio.model.enums.ErrorAction` |
| `common/COMMON.cpy` | `CURR-USD/EUR/GBP/JPY/CAD` | `com.portfolio.model.enums.CurrencyCode` |

Every enum implements `CobolCoded` (exposing `getCode()`), declares a static
`fromCode(String)` factory, and has a matching JPA `AttributeConverter` in
`com.portfolio.model.converters` so it persists as the legacy COBOL code value.

## 2. DTOs (record layouts)

| COBOL Copybook | COBOL Record | Java DTO |
|---|---|---|
| `common/PORTFLIO.cpy` | `PORT-RECORD` | `com.portfolio.dto.common.PortfolioRecord` |
| `common/TRNREC.cpy` | `TRANSACTION-RECORD` | `com.portfolio.dto.common.TransactionRecord` |
| `common/POSREC.cpy` | `POSITION-RECORD` | `com.portfolio.dto.common.PositionRecord` |
| `common/HISTREC.cpy` | `HISTORY-RECORD` | `com.portfolio.dto.common.HistoryRecord` |
| `common/AUDITLOG.cpy` | `AUDIT-RECORD` | `com.portfolio.dto.common.AuditRecord` |
| `common/ERRHAND.cpy` | `ERR-MESSAGE` | `com.portfolio.dto.common.ErrorMessage` |
| `common/RETHND.cpy` | `RETURN-HANDLING` | `com.portfolio.dto.common.ReturnHandling` |
| `common/RTNCODE.cpy` | `RETURN-CODE-AREA` | `com.portfolio.dto.common.ReturnCodeArea` |
| `common/PORTVAL.cpy` | `VAL-*` groups | `com.portfolio.dto.common.ValidationResult` |
| `db2/DBTBLS.cpy` | `POSHIST-RECORD` | `com.portfolio.dto.common.PoshistRecord` |
| `db2/DBTBLS.cpy` | `ERRLOG-RECORD` | `com.portfolio.dto.common.ErrorLogRecord` |
| `batch/BCHCTL.cpy` | `BATCH-CONTROL-RECORD` | `com.portfolio.dto.batch.BatchControlRecord` |
| `batch/CKPRST.cpy` | `CHECKPOINT-CONTROL` | `com.portfolio.dto.batch.CheckpointControl` |
| `batch/PRCSEQ.cpy` | `PROCESS-SEQUENCE-RECORD` | `com.portfolio.dto.batch.ProcessSequenceRecord` |
| `online/INQCOM.cpy` | `INQCOM-AREA` | `com.portfolio.dto.online.InquiryRequest` |
| `online/DB2REQ.cpy` | `DB2-REQUEST-AREA` | `com.portfolio.dto.online.Db2Request` |
| `online/ERRHND.cpy` | `ERROR-HANDLING` | `com.portfolio.dto.online.OnlineError` |

All DTOs use Lombok `@Data` / `@Builder`. `FILLER` fields are dropped.

## 3. Constants

| COBOL Copybook | COBOL Group | Java Constants Class |
|---|---|---|
| `common/COMMON.cpy` + `common/ERRHAND.cpy` | `RC-*` / `ERR-RETURN-CODES` | `com.portfolio.constants.ReturnCodes` |
| `common/RETHND.cpy` | `STD-ERROR-CODES` | `com.portfolio.constants.StandardErrorCodes` |
| `common/ERRHAND.cpy` | `ERR-VSAM-STATUSES` | `com.portfolio.constants.VsamStatusCodes` |
| `db2/SQLCA.cpy` | `SQL-STATUS-CODES` | `com.portfolio.constants.SqlStatusCodes` |
| `batch/BCHCON.cpy` | control values, process names, messages | `com.portfolio.constants.BatchConstants` |

## 4. JPA Entities

| COBOL / DB2 Source | Java Entity | Composite Key Class |
|---|---|---|
| `db2/db2-definitions.sql` — `PORTFOLIO_MASTER` | `com.portfolio.model.PortfolioMaster` | `com.portfolio.model.keys.PortfolioMasterKey` |
| `db2/db2-definitions.sql` — `INVESTMENT_POSITIONS` | `com.portfolio.model.InvestmentPosition` | `com.portfolio.model.keys.InvestmentPositionKey` |
| `db2/db2-definitions.sql` — `TRANSACTION_HISTORY` | `com.portfolio.model.TransactionHistory` | `com.portfolio.model.keys.TransactionHistoryKey` |
| `db2/POSHIST.sql` | `com.portfolio.model.PositionHistory` | `com.portfolio.model.keys.PoshistKey` |
| `db2/ERRLOG.sql` | `com.portfolio.model.ErrorLog` | `com.portfolio.model.keys.ErrorLogKey` |
| `db2/RTNCODES.sql` | `com.portfolio.model.ReturnCode` | `com.portfolio.model.keys.ReturnCodeKey` |

## 5. Flyway Migrations

| COBOL / DB2 Source | Flyway Script |
|---|---|
| `db2-definitions.sql` lines 10-24 | `src/main/resources/db/migration/V1__create_portfolio_master.sql` |
| `db2-definitions.sql` lines 29-41 | `V2__create_investment_positions.sql` |
| `db2-definitions.sql` lines 46-62 | `V3__create_transaction_history.sql` |
| `db2/POSHIST.sql` | `V4__create_poshist.sql` |
| `db2/ERRLOG.sql` | `V5__create_errlog.sql` |
| `db2/RTNCODES.sql` | `V6__create_rtncodes.sql` |
| `db2-definitions.sql` lines 82-92 | `V7__create_views.sql` |

## 6. DB2 Configuration

| COBOL Copybook | Java Class |
|---|---|
| `db2/DBPROC.cpy` — `CONNECT-TO-DB2`, `DISCONNECT-FROM-DB2`, `DB2-ERROR-ROUTINE`, `CHECK-SQL-STATUS` | `com.portfolio.config.DataSourceConfig` |

## 7. Representative field-level mappings

| COBOL Copybook | COBOL Field | Java Class | Java Field | Type Conversion |
|---|---|---|---|---|
| `PORTFLIO.cpy` | `PORT-ID PIC X(8)` | `PortfolioRecord` / `PortfolioMaster` | `portfolioId` | `String` |
| `PORTFLIO.cpy` | `PORT-TOTAL-VALUE PIC S9(13)V99 COMP-3` | `PortfolioRecord` | `totalValue` | `BigDecimal` |
| `PORTFLIO.cpy` | `PORT-CASH-BALANCE PIC S9(13)V99 COMP-3` | `PortfolioRecord` | `cashBalance` | `BigDecimal` |
| `PORTFLIO.cpy` | `PORT-CREATE-DATE PIC 9(8)` | `PortfolioRecord` | `createDate` | `LocalDate` |
| `PORTFLIO.cpy` | `PORT-STATUS` (88: A/C/S) | `PortfolioRecord` | `status` | `PortfolioStatus` enum (persisted as `A/C/S`) |
| `PORTFLIO.cpy` | `PORT-CLIENT-TYPE` (88: I/C/T) | `PortfolioRecord` | `clientType` | `ClientType` enum |
| `TRNREC.cpy` | `TRN-DATE PIC X(8)` | `TransactionRecord` | `transactionDate` | `LocalDate` |
| `TRNREC.cpy` | `TRN-TIME PIC X(6)` | `TransactionRecord` | `transactionTime` | `LocalTime` |
| `TRNREC.cpy` | `TRN-QUANTITY PIC S9(11)V9(4) COMP-3` | `TransactionRecord` | `quantity` | `BigDecimal` |
| `TRNREC.cpy` | `TRN-AMOUNT PIC S9(13)V9(2) COMP-3` | `TransactionRecord` | `amount` | `BigDecimal` |
| `TRNREC.cpy` | `TRN-TYPE` (88: BU/SL/TR/FE) | `TransactionRecord` / `TransactionHistory` | `type` / `transactionType` | `TransactionType` enum |
| `TRNREC.cpy` | `TRN-STATUS` (88: P/D/F/R) | `TransactionRecord` / `TransactionHistory` | `status` | `TransactionStatus` enum |
| `TRNREC.cpy` | `TRN-CURRENCY PIC X(3)` | `TransactionRecord` / `TransactionHistory` | `currency` / `currencyCode` | `CurrencyCode` enum |
| `POSREC.cpy` | `POS-QUANTITY PIC S9(11)V9(4) COMP-3` | `PositionRecord` / `InvestmentPosition` | `quantity` | `BigDecimal` (precision 18, scale 4) |
| `POSREC.cpy` | `POS-COST-BASIS PIC S9(13)V9(2) COMP-3` | `PositionRecord` / `InvestmentPosition` | `costBasis` | `BigDecimal` (precision 18, scale 2) |
| `POSREC.cpy` | `POS-MARKET-VALUE PIC S9(13)V9(2) COMP-3` | `PositionRecord` / `InvestmentPosition` | `marketValue` | `BigDecimal` (precision 18, scale 2) |
| `HISTREC.cpy` | `HIST-BEFORE-IMAGE PIC X(400)` | `HistoryRecord` | `beforeImage` | `String` |
| `HISTREC.cpy` | `HIST-AFTER-IMAGE PIC X(400)` | `HistoryRecord` | `afterImage` | `String` |
| `AUDITLOG.cpy` | `AUD-TIMESTAMP PIC X(26)` | `AuditRecord` | `timestamp` | `LocalDateTime` |
| `AUDITLOG.cpy` | `AUD-ACTION` (88: CREATE/UPDATE/…) | `AuditRecord` | `action` | `AuditAction` enum (8-char codes) |
| `ERRHAND.cpy` | `ERR-SEVERITY PIC S9(4) COMP` | `ErrorMessage` | `severity` | `int` |
| `RETHND.cpy` | `MAX-RETRIES PIC 9(2) COMP VALUE 3` | `ReturnHandling.ReturnActions` | `maxRetries` | `int` (default 3) |
| `PORTVAL.cpy` | `VAL-MIN-AMOUNT`, `VAL-MAX-AMOUNT` | `ValidationResult` | `minAmount`, `maxAmount` | `BigDecimal` |
| `BCHCTL.cpy` | `BCT-PREREQ-JOBS OCCURS 10` | `BatchControlRecord` | `prerequisites` | `List<PrerequisiteJob>` |
| `CKPRST.cpy` | `CK-COMMIT-FREQ PIC 9(5) COMP VALUE 1000` | `CheckpointControl` | `commitFrequency` | `int` (default 1000) |
| `CKPRST.cpy` | `CK-MAX-ERRORS VALUE 100` | `CheckpointControl` | `maxErrors` | `int` (default 100) |
| `CKPRST.cpy` | `CK-MAX-RESTARTS VALUE 3` | `CheckpointControl` | `maxRestarts` | `int` (default 3) |
| `CKPRST.cpy` | `CK-PHASE` (88: 00/10/20/30/40) | `CheckpointControl` | `phase` | `CheckpointPhase` enum |
| `PRCSEQ.cpy` | `PSR-FREQ` (D/W/M) | `ProcessSequenceRecord` | `frequency` | `ProcessFrequency` enum |
| `PRCSEQ.cpy` | `PSR-RESTART` (Y/N) | `ProcessSequenceRecord` | `restartable` | `boolean` |
| `DB2REQ.cpy` | `DB2-SQLCODE PIC S9(9) COMP` | `Db2Request` | `sqlCode` | `int` |
| `INQCOM.cpy` | `INQCOM-FUNCTION` (MENU/INQP/INQH/EXIT) | `InquiryRequest` | `function` | `OnlineFunction` enum |
| `online/ERRHND.cpy` | `ERR-SEVERITY` (F/W/I) | `OnlineError` | `severity` | `ErrorSeverity` enum |
| `online/ERRHND.cpy` | `ERR-ACTION` (R/C/A) | `OnlineError` | `action` | `ErrorAction` enum |
| `DBTBLS.cpy` | `PH-*` financial amounts | `PoshistRecord` / `PositionHistory` | `quantity`, `price`, `amount`, `fees`, `totalAmount`, `costBasis`, `gainLoss` | `BigDecimal` |
| `DBPROC.cpy` | `DB2-MAX-RETRIES PIC 9(2) VALUE 3` | `DataSourceConfig.PortfolioDb2Properties` | `maxRetries` | `int` (default 3, property `portfolio.db2.max-retries`) |
