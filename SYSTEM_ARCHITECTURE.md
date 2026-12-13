# System Architecture

## Overview

SKG Event Organisers is a modular monolith application following a layered architecture pattern. The system consists of a Spring Boot backend, React frontend, and PostgreSQL database, communicating via REST APIs secured with JWT authentication.

## High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         React Frontend                           │
│                    (TypeScript + Vite)                          │
│                                                                 │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐       │
│  │  Pages   │  │Components│  │ Services │  │  Stores  │       │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘       │
└────────────────────────────────┬────────────────────────────────┘
                                 │ HTTPS / JSON
                                 ▼
┌─────────────────────────────────────────────────────────────────┐
│                      Spring Boot Backend                         │
│                       (Java 17 + Maven)                          │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                    REST Controllers                      │   │
│  │  AuthController | EventController | BookingController  │   │
│  └─────────────────────────────────────────────────────────┘   │
│                              │                                  │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                     Service Layer                        │   │
│  │  AuthService | EventService | BookingService            │   │
│  └─────────────────────────────────────────────────────────┘   │
│                              │                                  │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                   Repository Layer                       │   │
│  │  UserRepository | EventRepository | BookingRepository    │   │
│  └─────────────────────────────────────────────────────────┘   │
│                              │                                  │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                 Security Layer                           │   │
│  │  JWT Filter | Security Config | UserDetailsService       │   │
│  └─────────────────────────────────────────────────────────┘   │
└────────────────────────────────┬────────────────────────────────┘
                                 │ JPA / Hibernate
                                 ▼
┌─────────────────────────────────────────────────────────────────┐
│                      PostgreSQL Database                         │
│                                                                 │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐                    │
│  │  Users   │  │  Events  │  │ Bookings │                    │
│  └──────────┘  └──────────┘  └──────────┘                    │
└─────────────────────────────────────────────────────────────────┘
```

## Backend Architecture

### Layered Architecture

The backend follows a strict layered architecture with clear separation of concerns:

1. **Controller Layer** - Handles HTTP requests/responses, input validation
2. **Service Layer** - Contains business logic, transaction management
3. **Repository Layer** - Data access using Spring Data JPA
4. **Entity Layer** - JPA entities mapped to database tables
5. **DTO Layer** - Data transfer objects for API contracts

### Key Design Principles

- **DTO-First Development**: Entities are never exposed through REST APIs
- **Constructor Injection**: All dependencies injected via constructors
- **Interface-Based Services**: Service interfaces allow for easy testing and extension
- **Transactional Boundaries**: Service methods define transaction boundaries
- **Exception Handling**: Centralized global exception handler

### Security Architecture

```
Request → JwtAuthenticationFilter → SecurityConfig → Controller
                ↓
         JWT Validation
                ↓
         UserDetailsService
                ↓
         Security Context Population
```

**JWT Flow:**
1. User authenticates via `/auth/login`
2. `AuthenticationManager` validates credentials
3. `JwtService` generates HS256-signed token
4. Token stored in frontend (localStorage)
5. Subsequent requests include `Authorization: Bearer <token>`
6. `JwtAuthenticationFilter` validates token and populates Security Context
7. `SecurityConfig` enforces role-based access control

### Concurrency Control

The booking system prevents overselling through three independent layers:

1. **Pessimistic Locking**: `SELECT ... FOR UPDATE` on event row during booking
2. **Atomic Conditional Update**: `UPDATE ... WHERE available_seats >= :tickets`
3. **Database Constraints**: `CHECK (available_seats >= 0 AND available_seats <= total_seats)`

This ensures that even under high concurrency, the same seat cannot be sold twice.

## Frontend Architecture

### Component Structure

```
src/
├── components/     # Reusable UI components
├── pages/          # Route-level page components
├── services/       # API service layer
├── stores/         # State management (Zustand)
├── routes/         # Protected route wrappers
├── types/          # TypeScript type definitions
└── utils/          # Utility functions
```

### State Management

- **Zustand** for global state (authentication, toasts)
- **React useState/useEffect** for local component state
- **URL state** for search filters and navigation

### API Integration

- **Axios** for HTTP requests with interceptors
- **Automatic token injection** via request interceptor
- **Automatic error handling** via response interceptor
- **Centralized error message extraction**

### Routing

- **React Router 6** for client-side routing
- **Protected routes** for authenticated users
- **Role-based routes** for admin-only pages
- **Public routes** for login/register

## Database Architecture

### Schema Design

**Users Table**
- Stores customer and administrator accounts
- BCrypt password hashing
- Unique email constraint
- Role enum (CUSTOMER, ADMIN)

**Events Table**
- Stores event catalog
- Separate `event_date` (TIMESTAMP) and `event_time` (TIME) columns
- Category enum for classification
- Seat inventory tracking (total_seats, available_seats)
- Unique event_code constraint

**Bookings Table**
- Stores ticket reservations
- Booking reference sequence (SKG-BOOK-XXXX)
- Foreign keys to users and events
- Status enum (CONFIRMED, CANCELLED)
- Price locked at booking time

### Indexes

- `users(email)` - Fast login lookups
- `events(event_date)` - Event listing and filtering
- `events(category)` - Category-based searches
- `events(venue)` - Location-based searches
- `bookings(user_id)` - User booking history
- `bookings(event_id)` - Event booking reports
- `bookings(status)` - Status-based queries

### Migration Strategy

- **Flyway** for version-controlled migrations
- Migration files: `V{version}__{description}.sql`
- Automatic application on application startup
- Repeatable seed data with `ON CONFLICT DO NOTHING`

## Data Flow

### Booking Flow

```
1. User selects event and ticket count
2. Frontend POST /api/events/{id}/book
3. Controller validates request
4. Service begins transaction
   a. Lock event row (pessimistic)
   b. Validate event not past
   c. Validate seats available
   d. Atomic seat decrement
   e. Create booking record
   f. Commit transaction
5. Return booking confirmation
6. Frontend redirects to My Bookings
```

### Cancellation Flow

```
1. User requests cancellation
2. Frontend POST /api/bookings/{id}/cancel
3. Service validates ownership
4. Service begins transaction
   a. Lock event row
   b. Validate event not started
   c. Atomic seat increment
   d. Update booking status
   e. Commit transaction
5. Return updated booking
6. Frontend refreshes booking list
```

## Technology Stack

### Backend
- **Java 17** - LTS Java version
- **Spring Boot 3.4.5** - Application framework
- **Spring Data JPA** - ORM with Hibernate
- **Spring Security** - Authentication and authorization
- **JWT (jjwt)** - Token-based authentication
- **Flyway** - Database migrations
- **PostgreSQL** - Primary database
- **Maven** - Build tool
- **Swagger/OpenAPI** - API documentation

### Frontend
- **React 18** - UI library
- **TypeScript** - Type safety
- **Vite** - Build tool and dev server
- **Tailwind CSS** - Utility-first styling
- **React Router 6** - Client-side routing
- **Axios** - HTTP client
- **Zustand** - State management
- **Lucide React** - Icon library

### Development Tools
- **Git** - Version control
- **GitHub** - Code hosting
- **IntelliJ IDEA** - Backend IDE
- **VS Code** - Frontend IDE
- **Postman** - API testing
- **pgAdmin** - Database management

## Deployment Considerations

### Single-Instance Deployment
- Current architecture assumes single-instance deployment
- Pessimistic locking provides strong consistency
- Atomic updates prevent overselling even without locks

### Multi-Instance Deployment
For horizontal scaling, consider:
- Distributed locking (Redis)
- Optimistic concurrency with versioning
- Message queue for booking processing
- Database connection pooling configuration

### Security Hardening
- Use strong JWT secrets in production
- Enable HTTPS only
- Implement rate limiting
- Add CSRF protection for state-changing operations
- Regular security dependency updates

## Monitoring and Observability

### Logging
- SLF4J + Logback for structured logging
- Configurable log levels per package
- SQL query logging (disabled in production)

### Metrics (Future)
- Consider adding Micrometer for metrics
- Track booking success/failure rates
- Monitor seat availability trends
- API response time tracking

### Health Checks
- Spring Boot Actuator endpoints
- Database connectivity checks
- Custom health indicators for critical services
