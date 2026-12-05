# Car Rental System

A focused full-stack rental reservation demonstration. The React interface collects a requested vehicle type and rental period; a Java 21 Spring Boot API validates requests, checks the in-memory fleet, and confirms reservations. Availability is always checked again by the backend when a reservation is submitted.

This is an assessment project, not a production-ready rental platform.

## Features

- Supports exactly Sedan, SUV, and Van, with default capacities of 5, 3, and 2.
- Checks availability for a selected type and `[start, end)` rental period.
- Calculates the return date/time from a positive number of calendar rental days.
- Confirms a reservation or displays a meaningful validation/availability error.
- Prevents in-process overbooking for calls handled by the same backend instance.
- Provides a responsive, keyboard-accessible React form with loading and confirmation states.

## Technology stack

| Area | Technologies |
| --- | --- |
| Backend | Java 21, Spring Boot 3.4, Spring Web, Jakarta Bean Validation, Maven |
| Backend tests | JUnit 5, Mockito libraries via Spring Boot Test, MockMvc |
| Frontend | React 19, TypeScript, Vite, native Fetch API |
| Frontend tests | Vitest, React Testing Library, user-event, jsdom |

## Project structure

```text
backend/
  src/main/java/com/example/carrental/
    config/       CORS configuration
    controller/   REST endpoints
    dto/          Validated request and response types
    exception/    Domain exceptions and HTTP error mapping
    inventory/    Immutable fleet capacities
    model/        Car type, reservation, availability result
    repository/   Repository abstraction and in-memory implementation
    service/      Availability sweep and atomic reservation workflow
  src/test/       Service tests and REST integration tests
frontend/
  src/
    components/   Reservation form and status/confirmation display
    features/     Reservation types, API service, and custom hook
    pages/        Reservation page and user-visible tests
    services/     Shared Fetch client
```

## Architecture

The backend follows a small layered design:

- Controllers bind HTTP inputs, invoke services, and return response DTOs.
- DTOs keep the HTTP contract separate from the domain model and apply Bean Validation.
- `ReservationService` coordinates availability and repository writes. It synchronizes reservation creation so the check and save cannot race within this JVM.
- `AvailabilityService` calculates the interval end and peak occupancy.
- `ReservationRepository` is the storage boundary. The assessment uses a concurrent in-memory implementation; a persistent implementation can replace it without moving business logic into controllers.
- `CarInventory` owns the fixed per-type capacities.
- No individual `Car` entity is modeled: this scope books type capacity rather than assigning a physical vehicle. Vehicle identity/assignment would be added if fleet-level requirements called for it.

On the frontend, presentation components do not issue HTTP requests. A feature service uses the shared API client, and `useReservations` manages loading, results, errors, and duplicate-submit protection for the reservation page.

## REST API

All endpoints are under `/api`.

### `GET /api/cars/types`

Returns the supported values:

```json
["SEDAN", "SUV", "VAN"]
```

### `GET /api/availability?carType=SUV&start=2026-12-10T10:00:00&days=3`

Returns HTTP 200 with an availability snapshot:

```json
{
  "carType": "SUV",
  "available": true,
  "availableCount": 2,
  "start": "2026-12-10T10:00:00",
  "end": "2026-12-13T10:00:00"
}
```

Availability is informational: another booking may consume capacity before submission. The create endpoint always checks it again.

### `POST /api/reservations`

Request:

```json
{
  "carType": "SUV",
  "start": "2026-12-10T10:00:00",
  "days": 3
}
```

Successful response is HTTP 201:

```json
{
  "reservationId": "generated-uuid",
  "carType": "SUV",
  "start": "2026-12-10T10:00:00",
  "end": "2026-12-13T10:00:00",
  "status": "CONFIRMED"
}
```

Invalid or malformed input returns HTTP 400. A valid request with no remaining capacity returns HTTP 409. Errors use this shape:

```json
{
  "timestamp": "2026-12-05T14:00:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "No SUV is available for the requested period",
  "details": {}
}
```

## Availability algorithm

Rental intervals are half-open: `[start, end)`. Existing and requested intervals overlap exactly when:

```text
existing.start < requested.end
&& requested.start < existing.end
```

The service counts reservations active at the requested start, then sweeps reservation start/end events strictly inside the requested interval. It groups all event changes at an identical timestamp before measuring occupancy, so a car returned at time `t` can be picked up at `t`. The maximum occupancy reached is the peak existing occupancy; the booking fits only if that peak is below fleet capacity.

This measures peak concurrent use rather than counting every reservation that intersects the request, which avoids false rejections for staggered reservations. For `n` total in-memory reservations and `k` matching reservations, filtering the repository is O(n), then sorting the event points is O(k log k); the sweep uses O(k) temporary space.

## Run locally

Requirements: Java 21, Maven, and Node.js supported by the installed Vite release.

Start the backend in one terminal from the project root:

```powershell
mvn -f backend\pom.xml spring-boot:run
```

Start the frontend in another terminal:

```powershell
Set-Location frontend
npm install
npm run dev
```

Open the Vite URL shown in the terminal (normally `http://localhost:5173`). The frontend defaults to `http://localhost:8080/api`. To change it, copy `frontend/.env.example` to `frontend/.env.local` and set `VITE_API_BASE_URL`. Backend CORS allows `localhost` and `127.0.0.1` on port 5173 by default; override the comma-separated list with the `FRONTEND_ORIGINS` environment variable.

## Tests and builds

Backend tests, including service and MockMvc integration tests:

```powershell
mvn -f backend\pom.xml test
```

Frontend user-flow tests and production build:

```powershell
Set-Location frontend
npm test
npm run build
```

## Important decisions and limitations

- `LocalDateTime` represents a local pickup time without a zone. Rental durations use `plusDays`, preserving the pickup time; daylight-saving transitions are not modeled.
- The repository is in-memory: reservations are lost on restart. The synchronized workflow protects concurrent create requests only within the same Spring service instance/JVM. It does not coordinate multiple processes or server instances.
- Availability check results may become stale; the backend performs the authoritative check during creation.
- Reservations are by car type and do not assign a physical vehicle. Customer accounts, cancellation, pricing, payments, authentication, and persistence are not implemented.

## Possible future improvements (not implemented)

- Persist reservations and enforce capacity using a transaction/lock shared across backend instances.
- Define a time-zone policy and model pickup/return instants explicitly.
- Add customer identity, cancellation, reservation lifecycle, and audit history.
- Assign physical vehicles and represent maintenance or other unavailable periods.
- Add deployment infrastructure or additional business features only if product requirements call for them.
