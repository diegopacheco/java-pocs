# Roadway Rentals

A car rental app built on Java 25 and Spring Boot 4.0.0. Spring WebFlux runs on Reactor Netty, and a single Netty server on port 8080 serves both the React + TypeScript UI and the REST API. Data lives in a SQLite file behind a HikariCP pool.

You choose pick-up and return dates and see which cars are free for those days. Each booking shows a clear price quote. Trips you book appear under My trips, where you can cancel them.

## How it Works?

1. The React app is built by Vite straight into `src/main/resources/static`, so the Spring Boot jar ships the UI.
2. Netty serves `GET /` from the classpath and routes `/api/*` to WebFlux controllers.
3. Controllers are plain blocking methods. With `spring.threads.virtual.enabled=true`, WebFlux runs them on virtual threads, so there is no reactive code in the domain.
4. `CorrelationIdFilter` reads or creates `X-Correlation-Id` and writes it into the Reactor context. Micrometer context-propagation restores it into the SLF4J MDC on the virtual thread, so `AppLogger` logs it on every line.
5. Services hold the rules: no overlapping bookings, the 1-30 day period, no pick-up in the past, and 10% off for 7+ days.
6. Spring Data JDBC repositories talk to SQLite through a small custom `SqliteDialect` and a HikariCP pool of 4 connections.
7. Dates are stored as ISO `yyyy-MM-dd` text, so the SQL range checks compare correctly.

## Architecture

![Architecture](docs/architecture.svg)

## Features

* **Date-aware fleet search**: only cars free for the chosen dates are listed, so you never book a car that is taken.
* **Category filter**: Economy, Compact, SUV, Electric, Luxury and Convertible help you narrow down quickly.
* **Live price quote**: the server computes the daily rate, day count, weekly discount and total before you confirm.
* **Weekly discount**: 7 days or more takes 10% off. The discount rounds down in cents, so the customer never pays more than the subtotal.
* **Double-booking protection**: an availability check and the insert run under one lock, and overlapping dates get a `409`.
* **Back-to-back rentals**: a car returned on a day can be picked up by someone else that same day.
* **My trips**: lists every reservation with its status, and a trip can be cancelled once (a second cancel gets a `409`).
* **Correlation ids**: every response echoes `X-Correlation-Id`, and every log line carries it.
* **Problem Details errors**: every error comes back as RFC 9457 JSON with a readable `detail`.

## Stack

* **Java 25**: records, pattern matching and virtual threads.
* **Spring Boot 4.0.0**: the latest Spring Boot generation, with Jackson 3 and modular auto-configuration.
* **Spring WebFlux on Reactor Netty**: one Netty server for the UI and the API.
* **Spring Data JDBC**: simple aggregate repositories without JPA overhead.
* **SQLite (sqlite-jdbc 3.50.3.0)**: a zero-ops embedded database in a single file.
* **HikariCP 7**: the connection pool, sized small because SQLite serializes writes.
* **Micrometer context-propagation**: carries the correlation id from the Reactor context into the MDC.
* **React 19 + TypeScript + Vite**: a typed UI that compiles into static files.
* **Node test runner**: runs the frontend tests with no test library.

## Contracts / APIs

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/cars?category=&pickupDate=&returnDate=` | Fleet, optionally filtered by category and availability |
| `GET` | `/api/cars/{id}` | One car |
| `GET` | `/api/quote?carId=&pickupDate=&returnDate=` | Price quote for a car and period |
| `POST` | `/api/reservations` | Book a car |
| `GET` | `/api/reservations` | All reservations, newest first |
| `POST` | `/api/reservations/{id}/cancel` | Cancel a reservation |

Book a car:

```bash
curl -X POST http://localhost:8080/api/reservations \
  -H 'Content-Type: application/json' \
  -d '{"carId":5,"customerName":"Ana","customerEmail":"ana@mail.com","pickupDate":"2026-12-01","returnDate":"2026-12-09"}'
```

```json
{"id":1,"car":{"id":5,"make":"Toyota","model":"RAV4","year":2025,"category":"SUV","seats":5,"transmission":"AUTOMATIC","fuel":"HYBRID","dailyRateCents":7900,"color":"#6b8f71","tagline":"Room for the trip and the detours"},"customerName":"Ana","customerEmail":"ana@mail.com","pickupDate":"2026-12-01","returnDate":"2026-12-09","totalCents":56880,"status":"CONFIRMED"}
```

Errors:

| Status | When |
|---|---|
| `400` | Invalid body, pick-up in the past, return not after pick-up, or more than 30 days |
| `404` | Unknown car or reservation |
| `409` | Car already booked for overlapping dates, or reservation already cancelled |

## Key data structures and design decisions

* **`RentalPeriod` record**: validates itself in its compact constructor, so an invalid period cannot exist inside the domain. `RentalPeriodParser` adds the "not in the past" rule with an injected `Clock`.
* **`Pricing` + `Quote`**: one pure function for every price shown or stored. Money is `long` cents end to end, never floating point.
* **Overlap rule**: a car is booked when `pickup_date < :returnDate AND return_date > :pickupDate`. This is a half-open interval, which is why the return day frees the car.
* **`SqliteDialect`**: Spring Data JDBC has no SQLite dialect. This one extends `AnsiDialect` with `LIMIT/OFFSET`, no lock clause and lowercase identifiers.
* **Date storage**: entity writes in Spring Data JDBC 4.0 turn `LocalDate` into a `Timestamp`. sqlite-jdbc runs with `date_class=TEXT&date_string_format=yyyy-MM-dd`, so stored values and query parameters share one sortable text format.
* **Booking lock**: a `ReentrantLock` makes the availability check and the insert atomic for this single-instance app.
* **Centralized concerns**: there is one `AppLogger`, one `@RestControllerAdvice`, one `Clock` bean, one `@ConfigurationProperties` record and one frontend `request()` HTTP client.

## Project layout

```
src/main/java/com/github/diegopacheco/rentalcar
  RentalCarApplication.java
  car/          Car, CarRepository, CarService, CarController
  reservation/  Reservation, Pricing, Quote, ReservationService, ReservationController
  period/       RentalPeriod, RentalPeriodParser
  config/       SqliteDialect, SqliteJdbcConfig, ClockConfig, AppProperties
  logging/      AppLogger, CorrelationIdFilter, LoggingConfig
  common/       RentalException hierarchy
  web/          ApiErrors
src/main/resources  application.properties, schema.sql, data.sql
frontend/src        App, components, api, http, format (+ tests)
scripts/            setup, start, stop, status, test, ui, sql console
```

## How to run

Requirements: Java 25 (picked from `.sdkmanrc` when SDKMAN is installed), Node 24 with npm, and `sqlite3` for the SQL console.

```bash
./scripts/setup.sh
./scripts/start-all.sh
./scripts/test-all.sh
./scripts/stop-all.sh
```

Tests:

* Backend (15): `RentalPeriodTest`, `PricingTest`, and `ReservationApiTest`, which boots the app on a random Netty port against a temp SQLite file.
* Frontend (5): `format.test.ts` for day counting across month ends and daylight saving, exact money formatting, and trip validation.

## Printscreens

### Fleet

![Fleet](printscreens/01-fleet.png)

The landing page. The headline sits next to the date picker, which counts the days of the trip. Under it, the fleet shows the cars free for those dates, cheapest first.

### Full fleet

![Full fleet](printscreens/02-fleet-grid.png)

The whole grid. Each card shows the car drawn in its own paint color, its specs, the daily rate, and the total before discounts for the chosen dates.

### Category filter

![SUV filter](printscreens/03-filter-suv.png)

The SUV chip is selected. The server filters by category and availability together.

### Booking with a weekly discount

![Booking quote](printscreens/04-booking-quote.png)

The side panel for an 8-day Tesla Model 3 rental. The quote comes from `/api/quote`: 8 days at $89, minus the 10% weekly discount, for a $640.80 total.

### Booking confirmed

![Booking confirmed](printscreens/05-booking-confirmed.png)

After `POST /api/reservations` the panel shows the reservation number. The fleet refreshes, so the car no longer shows for those dates.

### My trips

![My trips](printscreens/06-my-trips.png)

Every reservation, newest first. Confirmed trips can be cancelled, and cancelled ones are faded. The badge in the header counts the trips that are still confirmed.

## Scripts

All scripts live in `scripts/` and run from any directory of the repository.

| Script | What it does |
|---|---|
| `./scripts/setup.sh` | Installs dependencies and builds the frontend and the backend |
| `./scripts/start-all.sh` | Builds and starts the app on Netty, then prints the full link of each service |
| `./scripts/status.sh` | Shows the app port as UP or DOWN |
| `./scripts/test-all.sh` | Runs the frontend and backend test suites |
| `./scripts/ui.sh` | Opens the UI in the browser |
| `./scripts/stop-all.sh` | Stops the app |
| `./scripts/sql-console.sh` | Opens a `sqlite3` console on `data/rental.db` |

Ports are declared in `scripts/ports.env`. UI and API share one Netty port: `http://localhost:8080` and `http://localhost:8080/api`.

```bash
./scripts/setup.sh
./scripts/start-all.sh
./scripts/status.sh
./scripts/ui.sh
./scripts/stop-all.sh
```
