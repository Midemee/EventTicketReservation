# Event Ticket Reservations

A ticket reservation system for small events: Spring Boot REST API, PostgreSQL, Kafka, and a React frontend.

**Live URL:** https://unlisted-apply-macaw.ngrok-free.dev
(ngrok's free plan shows a one-time "Visit Site" page first. The app is self-hosted, see [Deployment](#deployment).)

## Features

- Events: create, read, update, delete. Each event shows how many seats are left.
- Reservations: book up to 5 tickets, cancel a reservation.
- Business rules: never oversell (also under simultaneous requests), max 5 tickets per reservation, no bookings for past events.
- Kafka: `reservation.created` and `reservation.cancelled` are published after the database commit; a consumer in the same app keeps the `sales_summary` table (tickets sold + revenue per event) up to date.
- React: event list with seats left, reservation form, sales summary page, all with loading and error states.

## Tech stack

| Layer | Tools |
|---|---|
| Backend | Java 21, Spring Boot 3.5, Spring Data JPA, Spring Kafka, Flyway, Lombok, springdoc (Swagger UI) |
| Database | PostgreSQL 16, schema created by Flyway migrations (`ddl-auto: validate`) |
| Messaging | Apache Kafka 3.8 (KRaft, single broker) |
| Frontend | React 19, Vite, Tailwind CSS v4, react-router |
| Tests | JUnit 5, AssertJ, Awaitility, Testcontainers (real Postgres + Kafka) |
| Ops | Docker, Docker Compose, Nginx, GitHub Actions, ngrok |

## Project structure

```
backend/     Spring Boot API (controller, service, repository, entity, dto, kafka, exception, config)
frontend/    React app (api, components, pages, utils) + Nginx config for the container
deploy/      deploy.sh and the host Nginx site config
docs/        assignment brief, deployment runbook, diagrams
.github/     CI/CD workflow
```

## How the important parts work

- **Seats left** is never stored. It is calculated as `capacity - SUM(number_of_tickets)` of RESERVED reservations.
- **No overselling:** `reserve()` runs in one transaction and locks the event row first (`SELECT ... FOR UPDATE`, pessimistic write lock). A second simultaneous request waits for the lock, then sees the updated seat count. Cancelling also locks the reservation row, so a double cancel cannot be counted twice.
- **Price snapshot:** each reservation stores the ticket price at booking time, so a later price change does not change past revenue.
- **Kafka after commit:** messages are sent only after the transaction commits, so a rolled-back booking never produces an event. The consumer updates `sales_summary` with one atomic `INSERT ... ON CONFLICT DO UPDATE`.
- **Errors:** a global exception handler returns one JSON shape for every error (`timestamp, status, error, message, path, fieldErrors`) with the right status code: 400 validation / more than 5 tickets, 404 not found, 409 past event / not enough seats / already cancelled / event has reservations.

Diagrams: [`docs/diagrams/`](docs/diagrams/) (class, use case, service layer).

## API

Swagger UI: http://localhost:8080/swagger-ui.html (when running locally)

| Method | Path | Description |
|---|---|---|
| GET | `/api/events` | List events (sorted by date) with seats left |
| GET | `/api/events/{id}` | One event with seats left |
| POST | `/api/events` | Create an event |
| PUT | `/api/events/{id}` | Update an event |
| DELETE | `/api/events/{id}` | Delete an event (409 if it has reservations) |
| POST | `/api/events/{id}/reservations` | Reserve tickets |
| PATCH | `/api/reservations/{id}/cancel` | Cancel a reservation |
| GET | `/api/sales-summary` | Tickets sold and revenue per event |

Dates need a time zone, e.g. `"2026-12-20T18:00:00Z"`.

## Run locally

Requirements: Docker with Docker Compose. For development without Docker for the apps: Java 21 and Node 20.19+.

### Everything with one command

```bash
cp .env.example .env        # then set your own DB_PASSWORD
docker compose up -d --build
```

- App: http://localhost:3000
- API + Swagger UI: http://localhost:8080/swagger-ui.html

Stop with `docker compose down` (add `-v` to also delete the database).

### Development mode

```bash
docker compose up -d postgres kafka     # only the infrastructure

cd backend && ./mvnw spring-boot:run    # API on :8080 (reads ../.env)

cd frontend && npm install && npm run dev   # app on http://localhost:5173, /api is proxied to :8080
```

### Tests

```bash
cd backend && ./mvnw verify
```

Tests start real Postgres and Kafka containers with Testcontainers, so Docker must be running.

| Test | What it proves |
|---|---|
| `ReservationServiceTest` | 8 threads race for the last seat and exactly 1 wins; not enough seats; more than 5 tickets; past event; cancel frees seats; cancelling twice returns 409 |
| `SalesSummaryConsumerTest` | book, book, cancel through Kafka gives the correct tickets sold and revenue, using the booking-time price |
| `SalesSummaryServiceTest` | the sales summary endpoint returns the event name, tickets and revenue |

## Deployment

I was able to get a domain on DuckDns but i could not get a VPS (I successfully signed up on Oracle Cloud but the Network settings failed several times), so the app is self-hosted on my own Ubuntu 24.04 laptop, set up the same way a VPS would be:

```
browser --HTTPS--> ngrok --> host Nginx :80 --> frontend container :3000 (Nginx) --/api--> backend :8080
```

- **Docker Compose** runs Postgres, Kafka, backend and frontend. All ports are bound to `127.0.0.1`, so only host Nginx is reachable.
- **Host Nginx** proxies the public domain to the frontend container.
- **HTTPS** comes from an ngrok tunnel with a free static domain (the laptop is behind a home router, so it cannot be reached directly).
- **CI/CD** (`.github/workflows/ci.yml`): on every push and PR, `backend` runs `./mvnw verify` and `frontend` runs lint + build. On a push to `main`, after both pass, `deploy` runs on a **GitHub Actions self-hosted runner** on the laptop: it writes `.env` from GitHub Secrets and runs `deploy/deploy.sh` (`git pull`, `docker compose up -d --build`, wait for `/actuator/health`).
- **Secrets:** the DB password is the GitHub Secret `DB_PASSWORD`. `.env` is git-ignored and no secrets are in the Git history. `DEPLOY_ENABLED` is a repository variable that switches the deploy job on.

Step-by-step runbook: [`docs/DEPLOYMENT.md`](docs/DEPLOYMENT.md). A screen recording of the deployment is included with the submission, as the brief asks when no server is available.

## Not finished / known limitations

- **Hosting:** the live URL only works while my laptop is on and the ngrok tunnel is running. On a real VPS, I would use host Nginx + Let's Encrypt (certbot) instead of ngrok; the deploy script and Compose setup stay the same.
- **Lost messages if Kafka is down:** if Kafka is unavailable at booking time, the reservation is saved but its Kafka message is lost and the sales summary misses it. Fix: the transactional outbox pattern.
- **Double counting on redelivery:** Kafka delivers at least once, so a redelivered message could be counted twice. Fix: store processed `reservationId + topic` and skip duplicates.
- **No organizer UI:** creating, editing and deleting events and cancelling reservations work through the API (Swagger UI / Postman), but have no screens in the React app.
- **No authentication**, and no frontend tests.

## Use of AI tools

I used **Claude Code** (Anthropic's AI coding assistant) in my project as a pair programmer and a tutor.
I starting off by providing the Uml diagrams i created on draw.io for Claude to understand the project structure, activity flow, and i also provided the service layer methods to work with. Then Claude AI handled these parts: 

- planning the design (locking strategy, Kafka after-commit publishing, sales summary upsert) and the vertical-slice order;
- generating code, which I reviewed, ran and tested myself on (Postman, Swagger, browser, DBeaver): backend slices, React pages and components, tests, Dockerfiles, docker-compose, the GitHub Actions workflow;
- explaining concepts I had not used before (pessimistic locking, Kafka, Flyway, Testcontainers, React hooks, Nginx, self-hosted runners);
- debugging, and the deployment steps and this documentation.

All design decisions were provided by me and the AI contributions was thoroughly assessed by me.
Author: Aramide Ashiwaju
