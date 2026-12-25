# Smart Parking Management System

Phase 1 implementation: modular monolith architecture, React frontend foundation, Spring Boot backend foundation, MySQL/Redis infrastructure, Flyway baseline schema, Docker containers, and health endpoints.

## Structure
- `backend/` — Java 21 Spring Boot modular monolith
- `frontend/` — React 19 + TypeScript + Vite
- `compose.yaml` — MySQL 8.4, Redis 7, backend, and Nginx frontend

## Requirements
- Java 21+
- Maven 3.9+
- Node.js 20.19+ (recommended) and npm
- Docker Desktop

## Local infrastructure
Copy `.env.example` to `.env`, then run:

```powershell
docker compose up --build
```

Backend health: `http://localhost:8080/api/v1/health` and `/actuator/health`  
Frontend: `http://localhost`  
Swagger: `http://localhost:8080/swagger-ui/index.html`

## Backend only
```powershell
cd backend
mvn spring-boot:run
```

## Frontend only
```powershell
cd frontend
npm install
npm run dev
```

## Architecture decisions
- Modular monolith for independent feature evolution without microservice operational overhead.
- Flyway is the source of truth for the relational schema.
- Redis is reserved for cache and temporary reservation infrastructure.
- JPA optimistic locking is prepared on parking slots through `@Version` in the future entity implementation.
- Database credentials are environment-driven; no secrets are committed.

## Phase 1 limitations
Authentication, booking logic, payments, WebSockets, and complete CRUD APIs are intentionally deferred to subsequent phases.

## Phase 2 status
Implemented JWT access tokens, BCrypt passwords, refresh-token persistence and rotation, account lockout, registration/login/logout, password reset tokens, method-level security configuration, `/api/v1/users/me`, RBAC DTO foundations, and React login/registration routing.

### Authentication test commands
```powershell
cd backend
..\tools-maven\apache-maven-3.9.12\bin\mvn.cmd test
cd ../frontend
npm run build
```

## Phase 3 status
Implemented organizations, parking locations, floors, zones, slot CRUD, bulk slot generation, status transitions, JPA optimistic locking, paginated/filterable location search, and a React parking management foundation.

### Phase 3 API groups
- `/api/v1/organizations`
- `/api/v1/parking-locations`
- `/api/v1/floors`
- `/api/v1/zones`
- `/api/v1/slots`

## Phase 4 status
Implemented normalized vehicle registration, customer-owned vehicle CRUD, primary vehicle selection, vehicle lookup for authorized staff, optimistic vehicle versioning, and a responsive React vehicle management page.

### Vehicle API
- `GET /api/v1/vehicles/me`
- `POST /api/v1/vehicles`
- `PUT /api/v1/vehicles/{id}`
- `DELETE /api/v1/vehicles/{id}`
- `GET /api/v1/vehicles/lookup/{registrationNumber}`

## Phase 5 status
Implemented booking and reservation-hold database migrations, JPA entities and repositories, overlap detection, idempotent hold and confirmation APIs, cancellation, hold expiry cleanup, generated booking references and QR payload values, and a React booking foundation.

### Booking API
- `POST /api/v1/bookings/holds`
- `POST /api/v1/bookings/confirm`
- `POST /api/v1/bookings/{id}/cancel`
- `GET /api/v1/bookings/me`

## Phase 6 status
Implemented parking-session migration and entities, operator/security check-in and check-out APIs, duplicate active-session prevention, booking and QR validation, manual and QR entry methods, unauthorized-vehicle tracking, actual entry/exit timestamps, slot occupancy updates, and a React operator console.

### Parking session API
- `POST /api/v1/parking-sessions/check-in`
- `POST /api/v1/parking-sessions/check-out`
- `GET /api/v1/parking-sessions/active`

## Phase 7 status
Implemented BigDecimal pricing rules and estimates, hourly/daily charge calculation, grace periods, maximum-daily caps, tax calculation, mock payment capture, payment history, idempotent refunds, invoice records, and a React payment foundation.

### Pricing and payment APIs
- `POST /api/v1/pricing/rules`
- `POST /api/v1/pricing/estimate`
- `POST /api/v1/payments`
- `GET /api/v1/payments/me`
- `POST /api/v1/payments/{id}/refunds`

## Phase 8 status
Implemented SockJS/STOMP WebSocket infrastructure, `/topic/notifications` live events, persisted in-app notifications, Spring Events, `@Async` notification processing, notification REST history, and a React live notification page.

### Realtime and notification APIs
- `/ws`
- `/topic/notifications`
- `GET /api/v1/notifications/me`

## Phase 9 status
Integrated a unified responsive customer dashboard shell, role-aware sidebar navigation, API-backed dashboard counts, existing vehicle/booking/payment/notification routes, loading indicators, and empty/error states across customer workflows.

### Customer routes
- `/dashboard`
- `/vehicles`
- `/bookings`
- `/payments`
- `/notifications`

## Phase 10 status
Implemented role-protected analytics APIs, parking summary metrics, location occupancy aggregation, vehicle distribution, booking/revenue chart payloads, CSV report export, a Recharts admin dashboard, and role-aware sidebar navigation.

### Analytics APIs
- `GET /api/v1/reports/dashboard`
- `GET /api/v1/reports/export/csv`

### Admin frontend route
- `/admin`

## Phase 11 status
Implemented membership plan and subscription entities/APIs, support tickets and agent updates, ticket feedback and ratings, parking location reviews, and a React membership/support page.

### Subscription and support APIs
- `GET /api/v1/subscriptions/plans`
- `POST /api/v1/subscriptions/plans`
- `POST /api/v1/subscriptions/subscribe`
- `GET /api/v1/subscriptions/me`
- `POST /api/v1/support/tickets`
- `GET /api/v1/support/tickets/me`
- `GET /api/v1/support/tickets`
- `PATCH /api/v1/support/tickets/{id}`
- `POST /api/v1/support/tickets/{id}/feedback`
- `POST /api/v1/support/locations/{locationId}/reviews`

### Customer route
- `/support`

## Phase 12 status
Added CORS controls, correlation-ID filtering and exception payloads, production profile settings, Docker health dependencies, Nginx security headers, overlap/concurrency test coverage, and final build verification.

## Verification commands
```powershell
cd backend
..\tools-maven\apache-maven-3.9.12\bin\mvn.cmd test
cd ../frontend
npm run build
cd ..
docker compose config
```

## Remaining production limitations
Real payment gateway credentials and webhooks, real SMS/email providers, Redis Pub/Sub across replicas, PDF generation, full Testcontainers integration, penetration testing, and external secret management are not implemented as credentials and infrastructure are environment-specific.
