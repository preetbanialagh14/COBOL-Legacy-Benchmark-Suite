# reporting-service

Java / Spring Boot 3.2 replacement for the three COBOL batch report
generators from the COBOL Legacy Benchmark Suite. The service exposes the
same reports over REST and can still emit the original 132-character
fixed-width output so results can be byte-for-byte diffed against the
legacy programs during cutover.

## COBOL-to-microservice mapping

| COBOL program   | Source                                 | REST endpoint                                             | Service class              |
|-----------------|----------------------------------------|-----------------------------------------------------------|----------------------------|
| `RPTPOS00.cbl`  | `src/programs/batch/RPTPOS00.cbl`      | `GET /api/v1/reports/positions/daily?date=yyyy-MM-dd`     | `PositionReportService`    |
| `RPTAUD00.cbl`  | `src/programs/batch/RPTAUD00.cbl`      | `GET /api/v1/reports/audit?startDate=&endDate=`           | `AuditReportService`       |
| `RPTSTA00.cbl`  | `src/programs/batch/RPTSTA00.cbl`      | `GET /api/v1/reports/statistics?date=yyyy-MM-dd`          | `StatisticsReportService`  |

All three endpoints accept `?format=json` (default, `application/json`),
`?format=legacy` (132-char fixed-width `text/plain`, mirroring the COBOL
REPORT-LINE layouts), and `?format=csv` (`text/csv`, provided for
analytics).

### Business logic fidelity notes

* `PositionReportService` ports the position loop from `RPTPOS00`
  lines 121&ndash;141. The change-percent formula `(current - previous)
  / previous * 100` is implemented with an explicit **zero-division
  guard** &mdash; the COBOL version relied on ON SIZE ERROR handling
  that silently left the change field uninitialised.
* `AuditReportService` aggregates `AUDIT_TRAIL` and `ERRLOG` by type,
  action, status, severity and program to reproduce the summary
  sections from `RPTAUD00` lines 126&ndash;137.
* `StatisticsReportService` computes batch metrics (total jobs,
  success/failure counts, success rate, average elapsed time) from
  `BATCH_CONTROL` rows, mirroring `RPTSTA00` lines 144&ndash;175.
  Average elapsed time is derived from `BCT_START_TIME`/`BCT_END_TIME`
  with midnight-rollover handling.
* COBOL return codes from `ERRHAND.cpy` / `RTNCODE.cpy` are captured by
  `ReturnCodeTracker` and surfaced on every HTTP response via the
  `X-Return-Code` and `X-Return-Code-Status` headers. HTTP status is
  mapped as 0&rarr;200, 4&rarr;200 (warning), 8/12&rarr;500,
  16&rarr;503.

## Build and run

Prerequisites: Java 17+, Maven 3.6+, Docker (only for the integration
tests that use Testcontainers).

```bash
cd services/reporting-service
mvn -DskipTests package
java -jar target/reporting-service-*.jar
```

Swagger UI is available at `http://localhost:8080/swagger-ui.html` and
the raw OpenAPI spec at `http://localhost:8080/v3/api-docs`.

### Datasource configuration

Defaults to `jdbc:postgresql://localhost:5432/reporting`
(user/password `reporting`). Override via environment variables:

| Variable               | Default                                       |
|------------------------|-----------------------------------------------|
| `REPORTING_DB_URL`     | `jdbc:postgresql://localhost:5432/reporting`  |
| `REPORTING_DB_USER`    | `reporting`                                   |
| `REPORTING_DB_PASSWORD`| `reporting`                                   |
| `SERVER_PORT`          | `8080`                                        |

## Database migrations

Flyway runs on application start and applies migrations from
`src/main/resources/db/migration`:

| Migration                      | Source                                      |
|--------------------------------|---------------------------------------------|
| `V1__create_poshist.sql`       | `src/database/db2/POSHIST.sql`              |
| `V2__create_errlog.sql`        | `src/database/db2/ERRLOG.sql`               |
| `V3__create_core_tables.sql`   | `src/database/db2/db2-definitions.sql`      |
| `V4__create_audit_trail.sql`   | `src/copybook/common/AUDITLOG.cpy`          |
| `V5__create_batch_control.sql` | `src/copybook/batch/BCHCTL.cpy`             |

DB2-specific syntax (`STOGROUP`, `BUFFERPOOL`, `SEGSIZE`, `PRIQTY`/
`SECQTY`, `COMPRESS`, `PARTITION BY RANGE` with hard-coded dates) has
been dropped; POSHIST is a plain table and can be partitioned natively
in PostgreSQL if needed.

To run migrations manually against a fresh PostgreSQL instance:

```bash
mvn flyway:migrate \
    -Dflyway.url=jdbc:postgresql://localhost:5432/reporting \
    -Dflyway.user=reporting -Dflyway.password=reporting
```

## Tests

```bash
mvn test            # unit + integration (Testcontainers, Docker required)
mvn -DskipITs test  # unit tests only
```

* **Unit tests** cover each service with mocked repositories (including
  the zero-division guard for change percent and the HH:mm:ss elapsed
  time parser) and the `LegacyReportFormatter` asserting every line is
  exactly 132 characters.
* **Integration test** (`ReportControllerIntegrationTest`) boots the
  full Spring context against a PostgreSQL container, runs Flyway,
  seeds fixtures through the JPA repositories and exercises each
  endpoint with `format=json`, `format=legacy` and `format=csv`.

## Legacy validation

The `format=legacy` responses preserve the exact column widths and
header layouts from the COBOL programs (see `LegacyReportFormatter`).
To validate against the original output:

```bash
curl -s "http://localhost:8080/api/v1/reports/positions/daily?date=2024-06-01&format=legacy" > new.txt
diff <(head -c -1 new.txt) expected_rptpos00.txt
```

Every non-empty line is padded to 132 characters with trailing spaces
to match `REPORT-LINE PIC X(132)` from `RPTPOS00.cbl`.
