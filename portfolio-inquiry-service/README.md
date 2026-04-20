# Portfolio Inquiry Service

A Java 17 / Spring Boot 3.x modernization of the COBOL online inquiry layer from this repository.
It replaces the CICS/VSAM/DB2-based programs with a REST API backed by PostgreSQL (or H2 in tests).

## COBOL → Java mapping

| COBOL artefact | Java replacement |
| --- | --- |
| `src/programs/online/INQONLN.cbl` (request router, `EVALUATE WS-COMMAREA-FUNCTION`, security gate) | `PortfolioInquiryController` + `SecurityConfig` |
| `src/programs/online/INQPORT.cbl` (VSAM keyed read of positions) | `PositionService` + `PositionRepository` |
| `src/programs/online/INQHIST.cbl` (DB2 cursor, 10-row fetch) | `TransactionHistoryService` + `TransactionRepository` |
| `src/copybook/online/INQCOM.cpy` (COMMAREA contract) | Path/query parameters + DTOs |
| `src/copybook/common/POSREC.cpy` | `InvestmentPosition` entity + `PositionResponse` DTO |
| `src/copybook/common/TRNREC.cpy` | `TransactionHistory` entity + `TransactionResponse` DTO |
| `src/copybook/online/ERRHND.cpy` + `ERRHAND.cpy` | `GlobalExceptionHandler` + `ErrorResponse` DTO |
| `src/database/db2/db2-definitions.sql` | `src/main/resources/db/migration/V1__init_schema.sql` (Flyway) |
| `src/maps/INQSET.bms` (POSMAP, HISMAP, ERRMAP) | JSON response bodies |

Decimal precision on `quantity`, `costBasis`, `marketValue`, `price` and `amount`
is preserved exactly (18,4 / 18,2) to match the COMP-3 picture clauses.

## Endpoints

All endpoints are under `/api/v1`:

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/portfolios/{portfolioId}` | Portfolio master record. |
| `GET` | `/portfolios/{portfolioId}/positions` | Replaces `INQPORT` – returns current positions. |
| `GET` | `/portfolios/{portfolioId}/transactions?page=0&size=10` | Replaces `INQHIST` – paginated transaction history ordered by date DESC. |

OpenAPI UI is served at `/swagger-ui.html`, JSON schema at `/v3/api-docs`.

## Security

`SecurityConfig` maps the 3-step `SECMGR` call from `INQONLN.cbl P050-SECURITY-CHECK`:

1. **Validate user** – request-level HTTP Basic/JWT (replaces `'V'`).
2. **Authorize resource** – `@PreAuthorize("hasRole('PORTFOLIO_READ')")` on each controller method (replaces `'A'` for resource `INQONLN` / access `READ`).
3. **Log access** – Spring MVC access logging plus a trace id per error response (replaces `'L'`).

Activate the `dev` or `test` profile to disable authentication for local development.

## Running locally

```bash
docker-compose up --build
```

Then hit:

```bash
curl http://localhost:8080/api/v1/portfolios/PORT0001/positions -u user:<generated password>
```

The Spring Security default user's generated password is printed to the application log on startup. Override via the standard Spring Security properties.

## Running tests

```bash
mvn test
```

- **Unit tests** cover services and the controller (`@WebMvcTest`).
- **Repository tests** use `@DataJpaTest` with H2 in PostgreSQL mode.
- **Integration tests** use `@SpringBootTest` with a random port and seed data through JPA.

## Architecture

```
HTTP Request
     │
     ▼
PortfolioInquiryController        (replaces INQONLN.cbl router)
     │
     ├──► PositionService         (replaces INQPORT.cbl)
     │       │
     │       └──► PositionRepository / PortfolioRepository
     │
     └──► TransactionHistoryService (replaces INQHIST.cbl)
             │
             └──► TransactionRepository / PortfolioRepository
                       │
                       ▼
                  PostgreSQL (Flyway migrations)
```
