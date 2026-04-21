# Inquiry Service (modernized `INQONLN` module)

A Spring Boot 3 / Java 17 REST API that replaces the CICS COBOL online
inquiry module at `src/programs/online/` in this repository. All business
logic, response codes, and retry behaviour from the original programs are
preserved; only the plumbing (CICS → HTTP, VSAM → JPA, DB2 → PostgreSQL,
RACF → JWT) has been modernised.

## COBOL → Modern mapping

| Original COBOL asset                                | Modern equivalent                                                                 |
|-----------------------------------------------------|-----------------------------------------------------------------------------------|
| `src/programs/online/INQONLN.cbl`                   | `controller/InquiryController.java` (dispatches by URL path instead of function code) |
| `src/programs/online/INQPORT.cbl`                   | `service/PortfolioPositionService.java`                                          |
| `src/programs/online/INQHIST.cbl`                   | `service/TransactionHistoryService.java` (+ Spring Data pagination, default size 10) |
| `src/programs/online/SECMGR.cbl`                    | `security/SecurityService.java`, `security/JwtAuthFilter.java`, `security/SecurityConfig.java` |
| `src/programs/online/ERRHNDL.cbl`                   | `exception/GlobalExceptionHandler.java`                                          |
| `src/programs/online/DB2ONLN.cbl`                   | HikariCP (`spring.datasource.hikari.maximum-pool-size=100` in `application.yml`) |
| `src/programs/online/DB2RECV.cbl`                   | Resilience4j `@Retry` (`db2recv` instance: 3 attempts, 2s wait)                  |
| `src/programs/online/CURSMGR.cbl`                   | Spring Data JPA `Page`/`Pageable`                                                |
| `src/programs/test/TSTGEN00.cbl`                    | `src/test/java/com/portfolio/inquiry/testdata/TestDataGenerator.java`            |
| `src/copybook/common/POSREC.cpy`                    | `model/PositionRecord.java`                                                      |
| `src/copybook/online/INQCOM.cpy`                    | Response envelope fields in `dto/*Response.java`                                 |
| `src/maps/INQSET.bms` (POSMAP/HISMAP/ERRMAP)        | `dto/PortfolioPositionResponse.java`, `dto/TransactionHistoryResponse.java`, `dto/ErrorResponse.java` |
| `src/database/db2/db2-definitions.sql`              | `src/main/resources/db/migration/V1__create_portfolio_master.sql`, `V2__create_investment_positions.sql` |
| `src/database/db2/POSHIST.sql`                      | `V3__create_transaction_history.sql`                                             |
| `src/database/db2/ERRLOG.sql`                       | `V4__create_errlog.sql`                                                          |
| AUTHFILE / AUDITLOG tables (SECMGR.cbl)             | `V5__create_audit_tables.sql`                                                    |
| `src/jcl/` deployment jobs                          | `.github/workflows/inquiry-service.yml`                                          |

## API endpoints

| Method | Path                                    | Replaces COBOL function | Description                                  |
|--------|-----------------------------------------|-------------------------|----------------------------------------------|
| GET    | `/api/v1/inquiry/portfolio/{accountNo}` | `INQP`                  | Returns portfolio positions for an account.  |
| GET    | `/api/v1/inquiry/history/{accountNo}`   | `INQH`                  | Returns paginated transaction history.       |
| GET    | `/api/v1/inquiry/health`                | -                       | Health probe.                                |

Swagger UI is available at `/swagger-ui.html` once the service is running.

### Portfolio example

```http
GET /api/v1/inquiry/portfolio/ACC1234567
Authorization: Bearer <jwt>
```

```json
{
  "accountNo": "ACC1234567",
  "positions": [
    {
      "fundId": "INV0000001",
      "fundName": "Fund 1000",
      "units": 150.0000,
      "costBasis": 1234.56,
      "marketValue": 1500.00,
      "currencyCode": "USD",
      "status": "A",
      "positionDate": "2024-04-01"
    }
  ],
  "responseCode": 0,
  "errorMessage": null,
  "traceId": "b1f0..."
}
```

Response codes mirror `INQCOM.cpy` / `SECMGR.cbl`:

| Code | Meaning                        |
|------|--------------------------------|
| 0    | success                        |
| 8    | access denied (HTTP 401 / 403) |
| 12   | system error (HTTP 500)        |

### History example

```http
GET /api/v1/inquiry/history/ACC1234567?page=0&size=10
```

Returns up to 10 rows per page, `ORDER BY TRANS_DATE DESC` (same contract
as `INQHIST.cbl` `WS-HISTORY-ENTRY OCCURS 10 TIMES`).

## Running locally

```bash
cd modernized/inquiry-service
docker compose up --build
# service on http://localhost:8080
# postgres on localhost:5432 (user/pass: portfolio/portfolio)
```

Stop with `docker compose down -v` to also remove the Postgres volume.

## Running tests

```bash
# Unit tests only
mvn -B test

# Unit + Testcontainers integration tests (requires Docker)
mvn -B verify
```

The integration suite uses Testcontainers to spin up a disposable
`postgres:16-alpine` per test class.

## Environment variables

| Variable                     | Default                                      | Description                              |
|------------------------------|----------------------------------------------|------------------------------------------|
| `SPRING_DATASOURCE_URL`      | `jdbc:postgresql://localhost:5432/portfolio` | JDBC URL.                                |
| `SPRING_DATASOURCE_USERNAME` | `portfolio`                                  | DB user.                                 |
| `SPRING_DATASOURCE_PASSWORD` | `portfolio`                                  | DB password.                             |
| `DB_POOL_MAX_SIZE`           | `100`                                        | HikariCP max pool size (DB2ONLN line 22).|
| `JWT_SECRET`                 | _dev placeholder_                            | HMAC secret for JWT auth (≥32 bytes).    |

## Source-to-file provenance

Every modernised component includes a Javadoc/SQL comment pointing at the
original COBOL program, paragraph, and line numbers. That makes the
mapping auditable: reviewers can open a file and trace every decision
back to the legacy source.
