# Test Report — SKG Event Organisers

**Project developer:** Shrikanth S Sanagoudar  
**Backend:** Java 17 / Spring Boot 3.4.5 · **Test framework:** JUnit 5 + Mockito + Spring Boot Test  
**Command:** `mvn clean test` (executed from the `backend/` directory)

---

## 1. Summary

| Metric | Result |
|---|---|
| Tests executed | 62 |
| Passed | 62 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build result | **SUCCESS** |

## 2. Results by test class

| Test class | Type | Tests | Result |
|---|---|---|---|
| `JwtServiceTest` | Unit (JWT issuance/validation) | 6 | PASS |
| `AuthServiceImplTest` | Unit (Mockito — registration/login) | 5 | PASS |
| `EventServiceImplTest` | Unit (Mockito — event lifecycle) | 11 | PASS |
| `BookingServiceImplTest` | Unit (Mockito — booking rules 1–10) | 11 | PASS |
| `GlobalExceptionHandlerTest` | Web MVC (exception → status mapping) | 6 | PASS |
| `AuthFlowIntegrationTest` | Integration (register/login/profile over HTTP) | 7 | PASS |
| `EventApiIntegrationTest` | Integration (event CRUD + RBAC over HTTP) | 6 | PASS |
| `BookingApiIntegrationTest` | Integration (booking/cancellation over HTTP) | 9 | PASS |
| `BookingConcurrencyIntegrationTest` | Integration (20-thread oversell race) | 1 | PASS |

## 3. Coverage of the specified business rules

| # | Rule | Verified by |
|---|---|---|
| 1 | Ticket count must be at least one | `BookingServiceImplTest`, `BookingApiIntegrationTest` (400 + field error) |
| 2 | Ticket count must be a whole number | `BookingRequestDTO` (`Integer` + bean validation), malformed JSON → 400 (`GlobalExceptionHandlerTest`) |
| 3 | Ticket count cannot exceed available seats | `BookingServiceImplTest`, `BookingApiIntegrationTest` (409) |
| 4 | Past events cannot be booked | `BookingServiceImplTest`, `BookingApiIntegrationTest` (409) |
| 5 | Every successful booking is persisted | `BookingApiIntegrationTest`, live smoke test |
| 6 | Total price uses the ticket price at booking time | `BookingServiceImplTest`, live smoke test (₹999.50 × 2 = ₹1999.00) |
| 7 | Only the booking owner can cancel | `BookingServiceImplTest`, `BookingApiIntegrationTest` (403) |
| 8 | Cancellation only before the event starts | `BookingServiceImplTest` |
| 9 | A booking cannot be cancelled twice | `BookingServiceImplTest`, `BookingApiIntegrationTest` (409) |
| 10 | Cancelled tickets are returned to inventory | `BookingServiceImplTest`, `BookingApiIntegrationTest` (seats restored), live smoke test (3→1→3) |

Additional areas covered: duplicate event code rejection, capacity shrink protection, JWT
expiry/tampering, role-based authorization (401/403), validation error envelopes
(400), 404/409/500 error mapping without stack-trace leakage.

## 4. Concurrency verification

`BookingConcurrencyIntegrationTest` runs 20 concurrent customers against an event with 5
remaining seats (one ticket each, simultaneous start via `CountDownLatch`):

- Exactly **5** booking transactions succeed.
- Exactly **15** transactions fail with `InsufficientSeatsException`.
- Final inventory is **0 available seats** — never negative, never oversold.

The same scenario runs against a real PostgreSQL container in
`PostgresBookingConcurrencyIT` (Testcontainers). That test is skipped automatically when
Docker is unavailable in the execution environment (`@Testcontainers(disabledWithoutDocker = true)`).

## 5. Live end-to-end smoke test

The application was additionally started and exercised over real HTTP
(`POST/GET/PUT /api/...` with JSON payloads and JWT headers). Observed results:

| # | Scenario | Observed |
|---|---|---|
| 1 | Request without token | 401 JSON envelope |
| 2 | Register new customer | 201, profile returned, password not exposed |
| 3 | Duplicate registration | 409 |
| 4 | Login | 200 + JWT bearer token |
| 5 | Customer creates event | 403 |
| 6 | Admin login + event creation | 201, `availableSeats == totalSeats` |
| 7 | Customer books 2 tickets | 201, `SKG-BOOK-1001`, total ₹1999.00, status CONFIRMED |
| 8 | Overbooking attempt (5 > 1 left) | 409 with seat-count message |
| 9 | Zero-ticket booking | 400 + field error `tickets` |
| 10 | My bookings listing | Reference, price and status correct |
| 11 | Cancellation | 200, status CANCELLED |
| 12 | Double cancellation | 409 |
| 13 | Seat inventory after cancel | Restored to original count |
| 14 | Admin views event bookings | 200; customer viewing same endpoint 403 |
| 15 | Event update + add seats | 200; totals and availability consistent |
| 16 | Search (name + venue + price range) | Correct filtered result |
| 17 | Swagger/OpenAPI document | Reachable (`/v3/api-docs` → 200) |

## 6. Notes

- Database-specific integration tests use the Flyway migration script as-is; the same
  migration validated against PostgreSQL semantics in every run (H2 runs in PostgreSQL
  compatibility mode) and is executed against real PostgreSQL by the Testcontainers test.
- Surefire XML/HTML reports are generated under `backend/target/surefire-reports/` on every
  `mvn test` execution.

---

*Test execution and report prepared as part of the development of SKG Event Organisers by
Shrikanth S Sanagoudar.*
