# Reporting Service (modernized)

Spring Boot 3 translation of the three COBOL batch reporting programs in the
COBOL Legacy Benchmark Suite:

| COBOL program | JCL                                  | Java entry point                                          |
|---------------|--------------------------------------|-----------------------------------------------------------|
| `RPTPOS00`    | `src/jcl/batch/RPTPOS.jcl` (19:30)   | `PositionReportService.generateDailyPositionReport`       |
| `RPTAUD00`    | `src/jcl/batch/RPTAUD.jcl` (19:35)   | `AuditReportService.generateAuditReport`                  |
| `RPTSTA00`    | `src/jcl/batch/RPTSTA.jcl` (19:40)   | `StatisticsReportService.generateStatisticsReport`        |

The service exposes a REST API (`/api/v1/reports/...`), scheduled jobs
replacing the JCL triggers, and CSV/PDF exports matching the legacy output.

## Running locally

```bash
cd modernized/reporting-service

# Tests (H2, no external DB required)
mvn -Dspring.profiles.active=test test

# Package & run
mvn -DskipTests package
java -jar target/reporting-service-*.jar
```

PostgreSQL is the expected runtime DB.  Set `DB_URL`, `DB_USERNAME`,
`DB_PASSWORD` environment variables or edit `application.yml`.

Flyway runs automatically on startup and applies `db/migration/V1__init_schema.sql`.

## REST API

| Method | Path                                               | Description                                   |
|--------|----------------------------------------------------|-----------------------------------------------|
| GET    | `/api/v1/reports/positions?date=YYYY-MM-DD`         | Position report JSON (RPTPOS00)               |
| GET    | `/api/v1/reports/positions/export?date=...&format=` | CSV or PDF download                           |
| POST   | `/api/v1/reports/positions/generate`                | Async generation                              |
| GET    | `/api/v1/reports/audit?date=YYYY-MM-DD`             | Audit report JSON (RPTAUD00)                  |
| GET    | `/api/v1/reports/audit/export?date=...&format=`     | CSV or PDF download                           |
| POST   | `/api/v1/reports/audit/generate`                    | Async generation                              |
| GET    | `/api/v1/reports/statistics?date=YYYY-MM-DD`        | Statistics report JSON (RPTSTA00)             |
| GET    | `/api/v1/reports/statistics/export?date=...&format=`| CSV or PDF download                           |
| POST   | `/api/v1/reports/statistics/generate`               | Async generation                              |
| GET    | `/api/v1/reports/health`                            | Health + COBOL mapping metadata               |

OpenAPI / Swagger UI is available at `/swagger-ui.html`.

## Scheduler (replaces JCL)

`ReportScheduler` registers three Spring `@Scheduled` methods:

| Method                     | Default cron           | Replaces        |
|----------------------------|------------------------|-----------------|
| `runPositionReport`        | `0 30 19 * * MON-FRI`  | `RPTPOS.jcl`    |
| `runAuditReport`           | `0 35 19 * * MON-FRI`  | `RPTAUD.jcl`    |
| `runStatisticsReport`      | `0 40 19 * * MON-FRI`  | `RPTSTA.jcl`    |

Each run:
1. attaches a correlation ID (`MDC`) so all logs for the run can be traced,
2. calls the matching service method,
3. writes the CSV/PDF export to `reporting.output.directory`,
4. logs completion with record count, elapsed millis and the COBOL-style
   return code (`RC=0` on success, `RC=12` on severe failure),
5. catches and logs errors without propagating (mirrors the `9999-ERROR-HANDLER`
   paragraph in the COBOL programs).

Set `reporting.schedule.enabled=false` (or env `SCHEDULER_ENABLED=false`) to
disable scheduled execution, e.g. in test environments.

## Data model mapping

### PositionRecord (`POSREC.cpy` → `INVESTMENT_POSITIONS`)

| Copybook field              | Java field                  | DB column          |
|-----------------------------|-----------------------------|--------------------|
| `POS-PORTFOLIO-ID`          | `id.portfolioId`            | `PORTFOLIO_ID`     |
| `POS-DATE`                  | `id.positionDate`           | `POSITION_DATE`    |
| `POS-INVESTMENT-ID`         | `id.investmentId`           | `INVESTMENT_ID`    |
| `POS-QUANTITY`              | `quantity` (scale 4)        | `QUANTITY`         |
| `POS-COST-BASIS`            | `costBasis` (scale 2)       | `COST_BASIS`       |
| `POS-MARKET-VALUE`          | `marketValue` (scale 2)     | `MARKET_VALUE`     |
| `POS-CURRENCY`              | `currency`                  | `CURRENCY_CODE`    |
| `POS-STATUS`                | `status`                    | `STATUS`           |
| `POS-LAST-MAINT-DATE`       | `lastMaintDate`             | `LAST_MAINT_DATE`  |
| `POS-LAST-MAINT-USER`       | `lastMaintUser`             | `LAST_MAINT_USER`  |

### TransactionRecord (`TRNREC.cpy` → `TRANSACTION_HISTORY`)

| Copybook field       | Java field         | DB column          |
|----------------------|--------------------|--------------------|
| `TRN-DATE`           | `transactionDate`  | `TRANSACTION_DATE` |
| `TRN-TIME`           | `transactionTime`  | `TRANSACTION_TIME` |
| `TRN-PORTFOLIO-ID`   | `portfolioId`      | `PORTFOLIO_ID`     |
| `TRN-SEQUENCE-NO`    | `sequenceNo`       | `SEQUENCE_NO`      |
| `TRN-INVESTMENT-ID`  | `investmentId`     | `INVESTMENT_ID`    |
| `TRN-TYPE` (BU/SL/TR/FE) | `TransactionType` enum | `TRANSACTION_TYPE` |
| `TRN-QUANTITY`       | `quantity`         | `QUANTITY`         |
| `TRN-PRICE`          | `price`            | `PRICE`            |
| `TRN-AMOUNT`         | `amount`           | `AMOUNT`           |
| `TRN-CURRENCY`       | `currency`         | `CURRENCY_CODE`    |
| `TRN-STATUS` (P/D/F/R) | `TransactionStatus` enum | `STATUS`     |

### AuditRecord (`AUDITLOG.cpy` → new `AUDIT_LOG`)

All fields from `AUDITLOG.cpy` (TIMESTAMP, SYSTEM-ID, USER-ID, PROGRAM,
TERMINAL, TYPE, ACTION, STATUS, PORTFOLIO-ID, ACCOUNT-NO, BEFORE-IMAGE,
AFTER-IMAGE, MESSAGE) are mapped directly to Java fields and DB columns.
Enum codes preserve the 4-character COBOL codes: `TRAN`, `USER`, `SYST`,
`SUCC`, `FAIL`, `WARN`.

### ErrorRecord (`ERRHAND.cpy` → new `ERROR_LOG`)

| `ERR-CATEGORY` values  | Meaning     |
|------------------------|-------------|
| `VS`                   | VSAM        |
| `VL`                   | Validation  |
| `PR`                   | Processing  |
| `SY`                   | System      |

`ERR-SEVERITY` retains the COBOL scale (`0=Success 4=Warning 8=Error
12=Severe 16=Terminal`) via `ErrorRecord.SEVERITY_*` constants and
`ReturnCodes`.

### BatchControlRecord (`BCHCTL.cpy` → new `BATCH_CONTROL`)

Composite key `(jobName, processDate, sequenceNo)` matches the COBOL `BCT-KEY`.
`BCT-STATUS` values `R / A / W / D / E` are represented by `BatchStatus`
enum.

### Db2StatsRecord (`DB2STAT.cbl WS-STATS-RECORD` → new `DB2_STATISTICS`)

Captures program ID, start/end timestamp, rows read/inserted/updated/deleted,
commits, rollbacks, CPU time, elapsed time, wait time and call count.  These
fields feed the accumulation loops in RPTSTA00.cbl (`2110-ACCUMULATE-DB2-METRICS`).

## Error handling

COBOL programs use a shared return-code framework
(`ERRHAND.cpy` + `RTNCODE.cpy`).  The Java service mirrors this:

| COBOL RC | Java `ReturnCodes` constant | HTTP status |
|----------|-----------------------------|-------------|
| 0        | `SUCCESS`                   | 200         |
| 4        | `WARNING`                   | 200         |
| 8        | `ERROR`                     | 500         |
| 12       | `SEVERE`                    | 500 (with `severe:true`) |
| 16       | `TERMINAL`                  | 500         |

`GlobalExceptionHandler` (a `@ControllerAdvice`) maps custom exceptions
(`ReportGenerationException`, `DataAccessException`) to these status codes,
includes the return code in the response body, and logs via SLF4J with a
correlation ID.

## Reconciliation during the strangler-fig transition

While both the COBOL and Java services are running in parallel:

1. **Run both for the same business date.**  Schedule the modern service
   to write CSV exports to the same mount as the legacy report output.
2. **Compare position reports** using the shared `PORTFOLIO_ID,
   INVESTMENT_ID` key.  Fields to diff: `marketValue`, `quantity`,
   `changePercent`.  Acceptable delta is `0.01` for money fields due to
   BigDecimal rounding — anything larger is a real regression.
3. **Compare audit summaries** on `(type, action, status)` group counts.
   The Java `controlSummary.reconciled` flag should be `true`; if it is
   `false`, investigate dropped audit records before cutting over.
4. **Compare statistics** on `totalCalls`, `totalElapsedSeconds`,
   `successRatePct` for the same report date.  `averageResponseMillis`
   should match the COBOL `WS-DB2-AVG-RESP` within `1ms`.
5. **Error log cross-check.**  The COBOL error file and the Java
   `ERROR_LOG` table should report the same severity counts per category.
6. **Cut-over readiness gate:** the above three report types must
   reconcile on three consecutive business days before stopping
   the corresponding JCL job.

## Testing

```bash
mvn -Dspring.profiles.active=test test
```

Unit tests cover:

- `PositionReportServiceTest` — change percent formula and zero-previous
  division guard (matches `RPTPOS00.cbl` lines 138–140).
- `AuditReportServiceTest` — grouping by type/action/status and control
  summary reconciliation logic.
- `StatisticsReportServiceTest` — DB2 accumulation, average response time,
  and batch success rate (matches `RPTSTA00.cbl` lines 168–170).
- `ReportControllerTest` — Spring MVC integration tests for each endpoint.
