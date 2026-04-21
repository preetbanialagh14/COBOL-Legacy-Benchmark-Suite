# Reporting Service

Modern Java 21 / Spring Boot 3 microservice that replaces the three COBOL batch
reporting programs from the benchmark suite:

| COBOL program                                        | Replacement                                                                               |
| ---------------------------------------------------- | ----------------------------------------------------------------------------------------- |
| `src/programs/batch/RPTPOS00.cbl` (Daily Position)   | [`PositionReportService`](src/main/java/com/clbs/reporting/service/PositionReportService.java)   |
| `src/programs/batch/RPTAUD00.cbl` (Audit)            | [`AuditReportService`](src/main/java/com/clbs/reporting/service/AuditReportService.java)         |
| `src/programs/batch/RPTSTA00.cbl` (Statistics)       | [`StatisticsReportService`](src/main/java/com/clbs/reporting/service/StatisticsReportService.java) |

The service preserves the COBOL business semantics end-to-end &mdash; in
particular, every COMP-3 packed-decimal field (quantity, cost basis, market
value, prices, elapsed / CPU time, etc.) is represented with `BigDecimal` so
rounding matches the legacy programs bit-for-bit.

## Architecture

```
src/main/java/com/clbs/reporting/
├── ReportingServiceApplication.java   # @SpringBootApplication + @EnableScheduling
├── controller/                        # REST surface (/api/reports/*)
├── service/                           # Business logic (one service per COBOL program)
├── repository/                        # Spring Data JPA repositories (replicate VSAM sequential reads)
├── model/                             # JPA entities + enums mirroring copybooks
├── dto/                               # Report envelopes returned to formatters
├── formatter/                         # JSON, CSV, PDF (iText), LegacyText (132-char)
├── exception/                         # Global handler mapping COBOL severities to HTTP
└── scheduler/                         # @Scheduled triggers replacing JCL schedule
```

## Running locally

```bash
# Start the service and a Postgres instance
docker compose up --build

# Or run directly (Java 21 + Maven 3.9+ required)
cd modern/reporting-service
mvn spring-boot:run
```

The OpenAPI-compatible REST endpoints are exposed at `http://localhost:8080`:

| Endpoint                                     | Replaces                                 |
| -------------------------------------------- | ---------------------------------------- |
| `GET /api/reports/positions`                 | `RPTPOS.jcl` → `RPTPOS00`                |
| `GET /api/reports/positions/{portfolioId}`   | Single-portfolio position report          |
| `GET /api/reports/audit`                     | `RPTAUD.jcl` → `RPTAUD00`                |
| `GET /api/reports/statistics`                | `RPTSTA.jcl` → `RPTSTA00`                |
| `POST /api/reports/generate`                 | JCL batch trigger (returns a job id)     |
| `GET /api/reports/status/{jobId}`            | Poll async generation status             |

Every GET endpoint accepts `format=json|csv|pdf|text` (the `text` option
emits the exact 132-character fixed-width layout of the legacy COBOL
report records).

## COBOL return codes → HTTP status

| Severity    | RC  | HTTP status                     |
| ----------- | --- | ------------------------------- |
| SUCCESS     | 0   | 200 OK                          |
| WARNING     | 4   | 200 OK (+`X-Reporting-Warning`) |
| ERROR       | 8   | 422 Unprocessable Entity        |
| SEVERE      | 12  | 500 Internal Server Error       |
| TERMINAL    | 16  | 503 Service Unavailable         |

Categories come straight from `ERRHAND.cpy` — `VS` → `VSAM`/`DATA_ACCESS`,
`VL` → `VALIDATION`, `PR` → `PROCESSING`, `SY` → `SYSTEM`.

## Database

[`V1__create_reporting_tables.sql`](src/main/resources/db/migration/V1__create_reporting_tables.sql)
creates:

* `positions`, `transactions` (replaces VSAM `PORTMSTR`, `TRANHIST`)
* `audit_log`, `error_log`
* `batch_statistics`, `db2_statistics`
* `position_history` — range-partitioned by `trans_date` (quarterly),
  preserving the partitioning strategy from the legacy `POSHIST.sql`.

All numeric columns corresponding to COMP-3 fields use `DECIMAL` with the
exact precision / scale of the COBOL PIC clauses.

## Scheduling

`ReportScheduler` fires daily on weekdays (cron configurable via properties),
matching the original JCL:

| Job                     | Default cron         |
| ----------------------- | -------------------- |
| Daily position report   | `0 0 18 * * MON-FRI` |
| Audit report            | `0 30 18 * * MON-FRI`|
| Statistics report       | `0 0 19 * * MON-FRI` |

## Tests

* Unit tests for each service (`PositionReportServiceTest`,
  `AuditReportServiceTest`, `StatisticsReportServiceTest`) use Mockito to
  verify the BigDecimal arithmetic, aggregation, grouping, exception
  flagging, and empty-input behaviour.
* `LegacyTextFormatterTest` asserts the 132-character banner, centred
  title, and `REPORT DATE:` header match the COBOL layout.
* `ReportingExceptionHandlerTest` exercises the severity → HTTP mapping.

Run everything with:

```bash
mvn -B verify
```

## CI

[`.github/workflows/reporting-service.yml`](../../.github/workflows/reporting-service.yml)
runs `mvn verify` on every push / PR touching this directory.
