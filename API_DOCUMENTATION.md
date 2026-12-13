# API Documentation

## Base URL

- **Development**: `http://localhost:8080/api`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI Spec**: `http://localhost:8080/v3/api-docs`

## Authentication

All protected endpoints require a valid JWT token in the `Authorization` header:

```
Authorization: Bearer <token>
```

Tokens are obtained via the `/auth/login` endpoint and are valid for 24 hours by default.

---

## Authentication Endpoints

### Register a new customer

```http
POST /api/auth/register
Content-Type: application/json
```

**Request Body:**
```json
{
  "fullName": "Ananya Rao",
  "email": "ananya.rao@example.com",
  "password": "Password123!"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "fullName": "Ananya Rao",
  "email": "ananya.rao@example.com",
  "role": "CUSTOMER",
  "createdAt": "2026-12-13T09:00:00",
  "updatedAt": "2026-12-13T09:00:00"
}
```

**Validation Rules:**
- `fullName`: 1-100 characters, required
- `email`: Valid email format, unique, required
- `password`: Minimum 8 characters, required

---

### Login

```http
POST /api/auth/login
Content-Type: application/json
```

**Request Body:**
```json
{
  "email": "ananya.rao@example.com",
  "password": "Password123!"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresAt": "2026-12-14T09:00:00",
  "user": {
    "id": 1,
    "fullName": "Ananya Rao",
    "email": "ananya.rao@example.com",
    "role": "CUSTOMER",
    "createdAt": "2026-12-13T09:00:00",
    "updatedAt": "2026-12-13T09:00:00"
  }
}
```

---

### Get current user profile

```http
GET /api/auth/me
Authorization: Bearer <token>
```

**Response (200 OK):**
```json
{
  "id": 1,
  "fullName": "Ananya Rao",
  "email": "ananya.rao@example.com",
  "role": "CUSTOMER",
  "createdAt": "2026-12-13T09:00:00",
  "updatedAt": "2026-12-13T09:00:00"
}
```

---

## Event Endpoints

### List all events

```http
GET /api/events?upcoming=true|false
Authorization: Bearer <token>
```

**Query Parameters:**
- `upcoming` (optional, default: `false`): Filter to show only upcoming events

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "eventCode": "BLR-TECH-2027",
    "name": "Bengaluru Tech Summit 2027",
    "description": "Karnataka's premier technology conference...",
    "venue": "Bangalore Palace, Bengaluru",
    "category": "CONFERENCE",
    "eventDate": "2027-03-15T09:00:00",
    "eventTime": "09:00:00",
    "ticketPrice": 2500.00,
    "totalSeats": 500,
    "availableSeats": 500,
    "status": "UPCOMING",
    "createdAt": "2026-12-13T09:00:00",
    "updatedAt": "2026-12-13T09:00:00"
  }
]
```

---

### Search events

```http
GET /api/events/search?name=&venue=&category=&dateFrom=&dateTo=&minPrice=&maxPrice=
Authorization: Bearer <token>
```

**Query Parameters (all optional):**
- `name`: Partial match on event name (case-insensitive)
- `venue`: Partial match on venue (case-insensitive)
- `category`: Exact match (CONFERENCE, CONCERT, THEATRE, CULTURAL, SPORTS, EXHIBITION, FOOD, RELIGIOUS, LITERARY)
- `dateFrom`: ISO datetime string (e.g., `2027-01-01T00:00:00`)
- `dateTo`: ISO datetime string (e.g., `2027-12-31T23:59:59`)
- `minPrice`: Minimum ticket price
- `maxPrice`: Maximum ticket price

**Response (200 OK):** Same structure as list events

---

### Get event details

```http
GET /api/events/{id}
Authorization: Bearer <token>
```

**Response (200 OK):** Same structure as list events (single object)

**Error Response (404 Not Found):**
```json
{
  "timestamp": "2026-12-13T09:25:50",
  "status": 404,
  "message": "Event not found: 999"
}
```

---

### Create event (ADMIN only)

```http
POST /api/events
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "eventCode": "BLR-MUSIC-2027",
  "name": "Carnatic Night at Chowdiah",
  "description": "An evening of classical Carnatic music...",
  "venue": "Chowdiah Memorial Hall, Bengaluru",
  "category": "CONCERT",
  "eventDate": "2027-04-10T18:30:00",
  "eventTime": "18:30:00",
  "ticketPrice": 800.00,
  "totalSeats": 300
}
```

**Response (201 Created):** Same structure as event details

**Validation Rules:**
- `eventCode`: 1-30 characters, unique, required
- `name`: 1-150 characters, required
- `venue`: 1-150 characters, required
- `category`: Valid enum value, required
- `eventDate`: Future date required
- `ticketPrice`: Non-negative, required
- `totalSeats`: Non-negative integer, required

---

### Update event (ADMIN only)

```http
PUT /api/events/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:** Same as create event

**Response (200 OK):** Same structure as event details

**Business Rules:**
- Total seats cannot be reduced below already booked seats
- Event code changes must maintain uniqueness

---

### Delete event (ADMIN only)

```http
DELETE /api/events/{id}
Authorization: Bearer <token>
```

**Response (200 OK):**
```json
{
  "status": 200,
  "message": "Event deleted successfully"
}
```

**Business Rules:**
- Events with existing bookings cannot be deleted (protected by foreign key constraint)

---

### Add seats to event (ADMIN only)

```http
POST /api/events/{id}/add-seats
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "seats": 50
}
```

**Response (200 OK):** Same structure as event details

---

### Get bookings for an event (ADMIN only)

```http
GET /api/events/{id}/bookings
Authorization: Bearer <token>
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "bookingReference": "SKG-BOOK-1001",
    "eventId": 1,
    "eventName": "Bengaluru Tech Summit 2027",
    "eventDate": "2027-03-15T18:30:00",
    "eventTime": "18:30:00",
    "venue": "Bangalore Palace, Bengaluru",
    "tickets": 2,
    "totalPrice": 5000.00,
    "status": "CONFIRMED",
    "bookingDate": "2026-12-13T09:25:29"
  }
]
```

---

## Booking Endpoints

### Book tickets (CUSTOMER only)

```http
POST /api/events/{id}/book
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "tickets": 2
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "bookingReference": "SKG-BOOK-1001",
  "eventId": 1,
  "eventName": "Bengaluru Tech Summit 2027",
  "eventDate": "2027-03-15T18:30:00",
  "eventTime": "18:30:00",
  "venue": "Bangalore Palace, Bengaluru",
  "tickets": 2,
  "totalPrice": 5000.00,
  "status": "CONFIRMED",
  "bookingDate": "2026-12-13T09:25:29"
}
```

**Business Rules:**
- Ticket count must be at least 1
- Event must not be in the past
- Sufficient seats must be available
- Price is locked at booking time

**Error Response (409 Conflict - Insufficient seats):**
```json
{
  "timestamp": "2026-12-13T09:25:50",
  "status": 409,
  "message": "Only 5 seat(s) available for event BLR-TECH-2027"
}
```

---

### Get my bookings (CUSTOMER only)

```http
GET /api/bookings/me
Authorization: Bearer <token>
```

**Response (200 OK):** Same structure as event bookings

---

### Cancel booking (CUSTOMER, owner only)

```http
POST /api/bookings/{id}/cancel
Authorization: Bearer <token>
```

**Response (200 OK):**
```json
{
  "id": 1,
  "bookingReference": "SKG-BOOK-1001",
  "eventId": 1,
  "eventName": "Bengaluru Tech Summit 2027",
  "eventDate": "2027-03-15T18:30:00",
  "eventTime": "18:30:00",
  "venue": "Bangalore Palace, Bengaluru",
  "tickets": 2,
  "totalPrice": 5000.00,
  "status": "CANCELLED",
  "bookingDate": "2026-12-13T09:25:29"
}
```

**Business Rules:**
- Only the booking owner can cancel
- Bookings can only be cancelled before the event starts
- Cancelled bookings return seats to inventory

---

## Error Responses

All error responses follow this format:

```json
{
  "timestamp": "2026-12-13T09:25:50",
  "status": 400,
  "message": "Validation failed for one or more fields",
  "errors": {
    "tickets": "Ticket count must be at least one",
    "email": "Email is already registered"
  }
}
```

**HTTP Status Codes:**
- `200` - Success
- `201` - Created
- `400` - Bad Request (validation error)
- `401` - Unauthorized (missing or invalid token)
- `403` - Forbidden (insufficient permissions)
- `404` - Not Found
- `409` - Conflict (business rule violation)
- `500` - Internal Server Error

---

## Rate Limiting

Currently, no rate limiting is implemented. Consider adding rate limiting for production deployments.

---

## Pagination

List endpoints currently return all results. Consider adding pagination for large datasets in production.
