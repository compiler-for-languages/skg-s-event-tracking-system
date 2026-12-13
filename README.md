# SKG EVENT ORGANISERS

**Enterprise Event Ticket Booking and Management System**

| |                                                                                                    |
|---|----------------------------------------------------------------------------------------------------|
| **Project developer & primary author** | Shrikanth S Sanagoudar                                                                             |
| **Backend** | Java 17 · Spring Boot 3.4.5 · Spring Security (JWT) · Spring Data JPA · Hibernate · Flyway · Maven |
| **Frontend** | React 18 · TypeScript · Vite · Tailwind CSS · React Router · Axios · Zustand · Lucide React        |
| **Database** | PostgreSQL (local)                                                                                 |
| **API documentation** | Swagger UI / OpenAPI 3                                                                             |

---

## 1. Project introduction

SKG Event Organisers is a complete event ticket booking and management platform.
Customers can discover events, search by multiple criteria, book tickets and
cancel eligible bookings. Administrators manage the full event lifecycle —
create, update, delete events, expand seat inventory and inspect bookings.

The system is built as a well-structured modular monolith following enterprise
Java conventions: layered architecture, DTO-first development, constructor-based
dependency injection, centralized exception handling and a JWT-secured REST API
with role-based access control. Ticket inventory is protected against
overselling by database-level concurrency controls.

## 2. Problem statement

Ticket booking platforms must guarantee that **the same seat is never sold
twice**, even when many customers book simultaneously. They must also provide
clear role separation (customer vs. administrator), consistent validation,
secure authentication and reliable cancellation handling with correct inventory
recovery. SKG Event Organisers addresses these requirements with a transactional
backend that is the single authority on ticket availability, and a professional
React frontend that connects every screen to a working API.

## 3. Features

**Customers**
- Register and sign in (JWT authentication, BCrypt password hashing)
- Browse upcoming and past events
- Search events by name, venue, category, date range and price range
- View event details with live seat availability
- Book tickets (validated quantity, price locked at booking time)
- View personal booking history with booking references
- Cancel eligible bookings before the event starts (tickets return to inventory)

**Administrators**
- Create events with unique event codes
- Update events (capacity changes respect already-booked seats)
- Delete events (blocked when bookings exist, preserving referential integrity)
- Add seats to an event
- View all bookings for any event

**Platform**
- Role-based navigation and protected routes in the frontend
- Consistent `ApiResponseDTO` error envelope with field-level validation errors
- Swagger UI for API exploration
- Responsive enterprise UI (see `DESIGN_SYSTEM.md`)

## 4. Technology stack

### Backend
- Java 17 (LTS), Spring Boot 3.4.x
- Spring Web, Spring Data JPA (Hibernate), Spring Security
- JWT (jjwt 0.12.x, HS256), BCrypt password hashing
- Jakarta Bean Validation, Flyway migrations
- PostgreSQL (primary database), springdoc-openapi (Swagger UI)
- JUnit 5, Mockito, Spring Boot Test, Testcontainers, H2 (PostgreSQL mode, tests only)
- Maven, SLF4J + Logback

### Frontend
- React 18, TypeScript, Vite
- Tailwind CSS (design tokens derived from the Atlassian design reference)
- React Router 6, Axios, Zustand, Lucide React icons

### Development tools
IntelliJ IDEA · VS Code · Git · GitHub · Postman · Swagger UI · pgAdmin

## 5. Architecture

Layered architecture with DTO-first development. Entities are never exposed
through REST APIs.

```
React Frontend (TypeScript)
        │  HTTPS / JSON
        ▼
REST Controller ──► Service Interface ──► Service Implementation
                                              │
                                              ▼
                                          Repository (Spring Data JPA)
                                              │
                                              ▼
                                          PostgreSQL
```

Key principles applied:
- **Single responsibility** — controllers stay thin; business rules live in services
- **Open/closed** — service interfaces allow extension without modifying callers
- **Dependency inversion** — constructor injection everywhere; no field injection
- **DTO-first** — separate request DTOs, response DTOs and JPA entities
- **Backend authority** — the frontend never decides ticket availability

## 6. Backend package structure

```
com.skg.eventorganisers
│
├── EventOrganisersApplication.java
│
├── config          SecurityConfig, CorsConfig, OpenApiConfig
├── controller      AuthController, EventController, BookingController, AdminController
├── service         AuthService, EventService, BookingService
│   └── impl        AuthServiceImpl, EventServiceImpl, BookingServiceImpl
├── repository      UserRepository, EventRepository, BookingRepository
├── entity          User, Event, Booking
│   └── enums       UserRole, EventCategory, BookingStatus
├── dto
│   ├── request     RegisterRequestDTO, LoginRequestDTO, EventRequestDTO,
│   │               BookingRequestDTO, AddSeatsRequestDTO
│   └── response    LoginResponseDTO, UserResponseDTO, EventResponseDTO,
│                   BookingResponseDTO, ApiResponseDTO
├── security        JwtService, JwtAuthenticationFilter, CustomUserDetailsService,
│                   JwtAuthenticationEntryPoint, JwtAccessDeniedHandler
├── exception       ResourceNotFoundException, EventNotFoundException, BookingException,
│                   InsufficientSeatsException, DuplicateResourceException,
│                   GlobalExceptionHandler
├── mapper          UserMapper, EventMapper, BookingMapper
└── util            SecurityUtils
```

## 7. Database schema

Managed by Flyway (`backend/src/main/resources/db/migration/V1__init_schema.sql`).

**USERS**

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK, identity |
| full_name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(150) | NOT NULL, UNIQUE |
| password | VARCHAR(100) | NOT NULL (BCrypt hash) |
| role | VARCHAR(20) | NOT NULL, CHECK (CUSTOMER, ADMIN) |
| created_at / updated_at | TIMESTAMP | NOT NULL |

**EVENTS**

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK, identity |
| event_code | VARCHAR(30) | NOT NULL, UNIQUE |
| name | VARCHAR(150) | NOT NULL |
| description | VARCHAR(2000) | |
| venue | VARCHAR(150) | NOT NULL |
| category | VARCHAR(30) | NOT NULL (enum) |
| event_date | TIMESTAMP | NOT NULL (authoritative start moment, `LocalDateTime`) |
| event_time | TIME | NOT NULL (time-of-day display/search column) |
| ticket_price | NUMERIC(12,2) | NOT NULL, CHECK ≥ 0 |
| total_seats | INTEGER | NOT NULL, CHECK ≥ 0 |
| available_seats | INTEGER | NOT NULL, CHECK ≥ 0 AND ≤ total_seats |
| created_at / updated_at | TIMESTAMP | NOT NULL |

**BOOKINGS**

| Column | Type | Constraints |
|---|---|---|
| id | BIGINT | PK, identity |
| booking_reference | VARCHAR(30) | NOT NULL, UNIQUE (e.g. `SKG-BOOK-1001`) |
| user_id | BIGINT | FK → users(id), NOT NULL |
| event_id | BIGINT | FK → events(id), NOT NULL |
| tickets | INTEGER | NOT NULL, CHECK ≥ 1 |
| total_price | NUMERIC(12,2) | NOT NULL, CHECK ≥ 0 |
| booking_date | TIMESTAMP | NOT NULL |
| status | VARCHAR(20) | NOT NULL, CHECK (CONFIRMED, CANCELLED) |

Indexes: `users(email)`, `events(event_date)`, `events(category)`, `events(venue)`,
`bookings(user_id)`, `bookings(event_id)`, `bookings(status)`.
A dedicated sequence `booking_reference_seq` (start 1001) generates booking references.

## 8. ER diagram

```mermaid
erDiagram
    USERS ||--o{ BOOKINGS : "places"
    EVENTS ||--o{ BOOKINGS : "receives"

    USERS {
        BIGINT id PK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR password
        VARCHAR role
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    EVENTS {
        BIGINT id PK
        VARCHAR event_code UK
        VARCHAR name
        VARCHAR description
        VARCHAR venue
        VARCHAR category
        TIMESTAMP event_date
        TIME event_time
        NUMERIC ticket_price
        INT total_seats
        INT available_seats
    }

    BOOKINGS {
        BIGINT id PK
        VARCHAR booking_reference UK
        BIGINT user_id FK
        BIGINT event_id FK
        INT tickets
        NUMERIC total_price
        TIMESTAMP booking_date
        VARCHAR status
    }
```

## 9. API documentation

Base URL: `http://localhost:8080/api` · Swagger UI: `http://localhost:8080/swagger-ui.html`

### Authentication
| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/auth/register` | Public | Register a customer |
| POST | `/auth/login` | Public | Login, returns JWT |
| GET | `/auth/me` | Authenticated | Current user profile |

### Events
| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/events` | ADMIN | Create event |
| GET | `/events?upcoming=true\|false` | Authenticated | List events |
| GET | `/events/search?name=&venue=&category=&dateFrom=&dateTo=&minPrice=&maxPrice=` | Authenticated | Multi-criteria search |
| GET | `/events/{id}` | Authenticated | Event details |
| PUT | `/events/{id}` | ADMIN | Update event |
| DELETE | `/events/{id}` | ADMIN | Delete event |
| POST | `/events/{id}/add-seats` | ADMIN | Increase seat inventory |
| GET | `/events/{id}/bookings` | ADMIN | Bookings for an event |

### Bookings
| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/events/{id}/book` | CUSTOMER | Book tickets — body: `{"tickets": 2}` |
| GET | `/bookings/me` | CUSTOMER | Personal bookings |
| POST | `/bookings/{id}/cancel` | CUSTOMER (owner) | Cancel a booking |

**Booking response example**

```json
{
  "id": 1,
  "bookingReference": "SKG-BOOK-1001",
  "eventId": 1,
  "eventName": "Tech Conference",
  "eventDate": "2027-03-15T18:30:00",
  "eventTime": "18:30:00",
  "venue": "Bengaluru Convention Centre",
  "tickets": 2,
  "totalPrice": 2000.00,
  "status": "CONFIRMED",
  "bookingDate": "2026-12-13T09:25:29"
}
```

**Error response example**

```json
{
  "timestamp": "2026-12-13T09:25:50",
  "status": 400,
  "message": "Validation failed for one or more fields",
  "errors": { "tickets": "Ticket count must be at least one" }
}
```

HTTP status usage: `400` invalid request · `401` unauthenticated · `403` forbidden ·
`404` not found · `409` booking/business conflict · `500` unexpected server error.

## 10. Authentication flow

1. The user registers (`POST /api/auth/register`); the password is hashed with BCrypt
   and stored — plaintext passwords are never persisted or returned.
2. The user logs in (`POST /api/auth/login`); `AuthenticationManager` validates the
   credentials against `CustomUserDetailsService`.
3. `JwtService` issues an HS256-signed JWT containing the email (subject) and role,
   valid for 24 hours by default (`jwt.expiration-ms`).
4. The frontend stores the token and sends `Authorization: Bearer <token>` on every
   request (axios interceptor).
5. `JwtAuthenticationFilter` validates the signature and expiry, then populates the
   Spring Security context with the user's `ROLE_CUSTOMER` / `ROLE_ADMIN` authority.
6. `SecurityConfig` enforces endpoint rules; missing authentication returns a JSON
   `401`, missing role returns a JSON `403`.

## 11. Booking workflow

```
Customer selects event → chooses ticket count → confirms
        │
        ▼
POST /api/events/{id}/book   (single @Transactional service method)
        │
        ├─ validate: tickets ≥ 1, event not past, seats available
        ├─ SELECT ... FOR UPDATE on the event row   (pessimistic lock)
        ├─ UPDATE events SET available_seats = available_seats - :tickets
        │       WHERE available_seats >= :tickets    (atomic conditional update)
        ├─ total_price = ticket_price × tickets      (price at booking time)
        ├─ INSERT booking (reference from booking_reference_seq, status CONFIRMED)
        ▼
BookingResponseDTO returned → shown under “My Bookings”
```

Cancellation mirrors the workflow: ownership check → status check → event-not-started
check → atomic seat return (`WHERE available_seats + :tickets <= total_seats`) →
status set to `CANCELLED`.

## 12. Concurrency handling

Overselling is prevented by three independent layers:

1. **Pessimistic locking** — `EventRepository.findByIdForUpdate` issues
   `SELECT … FOR UPDATE`, serializing concurrent booking transactions on the same event.
2. **Atomic conditional update** — `decreaseAvailableSeats` only succeeds
   (`UPDATE … WHERE available_seats >= :tickets`) when inventory remains, so a lost race
   is detected as zero affected rows and reported as HTTP 409.
3. **Database constraints** — `CHECK (available_seats >= 0 AND available_seats <= total_seats)`
   is the final guarantee at the storage layer.

All seat mutations happen inside `@Transactional` service methods; PostgreSQL is the
single source of truth (no Redis or in-memory inventory). The 20-thread oversell test in
`BookingConcurrencyIntegrationTest` proves that exactly the available number of tickets
can be sold; `PostgresBookingConcurrencyIT` repeats the test against real PostgreSQL via
Testcontainers (skipped automatically without Docker).

## 13. Installation instructions

**Prerequisites:** Java 17+ · Maven 3.9+ · Node.js 18+ · PostgreSQL 14+ · Git

```bash
git clone https://github.com/shrikanthsanagoudar/skg-event-organisers.git
cd skg-event-organisers
```

## 14. PostgreSQL configuration

```sql
CREATE DATABASE skg_event_organisers;
```

Backend connection defaults (override with environment variables):

| Variable | Default | Description |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/skg_event_organisers` | JDBC URL |
| `DB_USERNAME` | `postgres` | Database user |
| `DB_PASSWORD` | `postgres` | Database password |
| `JWT_SECRET` | local dev fallback | **Set a strong ≥32-char secret outside development** |
| `JWT_EXPIRATION_MS` | `86400000` (24 h) | Token lifetime |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://localhost:3000` | Allowed origins |

Flyway applies migrations automatically on startup:
- `V1__init_schema.sql` — creates users, events, bookings tables and indexes
- `V2__seed_karnataka_data.sql` — seeds Karnataka-based events and sample users

## 15. Backend execution

```bash
cd backend
mvn spring-boot:run
# API:      http://localhost:8080/api
# Swagger:  http://localhost:8080/swagger-ui.html
```

**Sample accounts** — The seed migration creates the following test accounts (password: `Password123!`):

| Email | Role | Name |
|---|---|---|
| `spandana.v@skgorganisers.com` | ADMIN | Spandana V |
| `ananya.rao@skgorganisers.com` | CUSTOMER | Ananya Rao |
| `rahul.hegde@skgorganisers.com` | CUSTOMER | Rahul Hegde |
| `kavya.kulkarni@skgorganisers.com` | CUSTOMER | Kavya Kulkarni |

**Creating additional administrators** — registration always creates CUSTOMER accounts.
Promote an account directly in the database:

```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'your.email@example.com';
```

## 16. Frontend execution

```bash
cd frontend
npm install
npm run dev
# App: http://localhost:5173  (the dev server proxies /api to localhost:8080)
```

Production build: `npm run build` (output in `frontend/dist/`). Optional overrides
can be placed in `frontend/.env` (see `.env.example`).

## 17. Testing instructions

```bash
cd backend
mvn clean test
```

- Unit tests (JUnit 5 + Mockito) cover JWT handling, registration/login, event
  lifecycle and all ten booking business rules.
- Integration tests (Spring Boot Test + MockMvc) exercise the HTTP layer end to end
  against a PostgreSQL-compatible database, including the concurrency race test.
- `PostgresBookingConcurrencyIT` runs against real PostgreSQL through Testcontainers
  and is skipped when Docker is unavailable.
- Surefire reports are written to `backend/target/surefire-reports/`.
- A consolidated result summary lives in [`docs/TEST_REPORT.md`](docs/TEST_REPORT.md).

## 18. Screenshots

Screenshots of the running application can be captured after local startup and are
stored in `docs/screenshots/` (login, registration, event dashboard, event details,
search, my bookings, admin dashboard, create/edit event, manage seats).

## 19. Known limitations

- No payment gateway integration — bookings are confirmed without a payment step.
- No email notifications for booking confirmation or cancellation.
- Event images are not supported; events are represented with typography and colour.
- Seat selection is quantity-based (no per-seat map).
- Single-instance deployment assumed for the pessimistic-locking strategy; a
  multi-instance deployment would additionally benefit from the atomic conditional
  updates, which already prevent overselling without cross-instance locks.
- Token revocation (logout server-side) is not implemented; tokens expire naturally.

## 20. AI usage disclosure

This project was developed by Shrikanth S Sanagoudar with occasional assistance from AI tools for debugging, code review, and technical clarification. All architectural decisions, implementation details, testing strategies, and project organization were made independently.

AI assistance was used for:
- Debugging specific error messages and stack traces
- Reviewing code for potential improvements
- Clarifying technical documentation
- Suggesting alternative approaches to implementation challenges

All AI-assisted code was reviewed, tested, and integrated by the developer. The project represents original work with AI serving as a supplementary tool rather than a primary author.

See the `prompts/` directory for actual AI conversation exports used during development.

---

**Author:** Shrikanth S Sanagoudar — project developer and primary author of SKG Event Organisers.
