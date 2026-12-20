# Mercedes-Benz Premium Marketplace

## Project domain

This Java university project is a premium automotive marketplace focused on Mercedes-Benz vehicles. It provides a sales listing marketplace with seller submissions and administrator verification, a separate car-sharing experience and booking requests, account registration and login, favorites, rental reviews, an administrator dashboard, multilingual UI (English, Russian and Kyrgyz), and a Mercedes assistant. This is an educational concept and is not an official Mercedes-Benz website.

## Technology

- Java 21, Spring Boot, Maven
- Spring MVC, Spring Security, Spring Data JPA, Thymeleaf
- PostgreSQL and Flyway
- HTML, CSS and JavaScript

## Build and run

### Requirements

- JDK 21
- Maven 3.9+
- PostgreSQL 15 or newer

Create a PostgreSQL database and login, then set the environment variables below. The defaults are intended for local development only.

```bash
export DB_URL='jdbc:postgresql://localhost:5432/mercedes'
export DB_USERNAME='mercedes'
export DB_PASSWORD='change-this-local-password'
mvn spring-boot:run
```

Open `http://localhost:8080`. Flyway applies the versioned migrations in `src/main/resources/db/migration` at startup; Hibernate checks the resulting schema. To build and run the automated tests:

```bash
mvn test
mvn package
```

Docker Compose is also available:

```bash
docker compose up --build
```

## Configuration and SQL

- `src/main/resources/application.properties` contains the application configuration. Database and AI credentials are read from environment variables; do not commit secrets.
- `src/main/resources/schema.sql` is a standalone SQL script for a fresh PostgreSQL database. It combines the checked-in Flyway migrations in version order, including their starter records. Run it with `psql -d mercedes -f src/main/resources/schema.sql` **instead of** Flyway for a manual database bootstrap. If using this manual route, set `SPRING_FLYWAY_ENABLED=false` when launching the app. The recommended route is to let Flyway create/update the schema automatically.
- `data.sql` is not required: the migration set includes the initial catalog and the three permitted rental/sharing vehicles.
- Optional assistant configuration: `OPENAI_API_KEY` enables the server-side OpenAI Responses API integration; `OPENAI_MODEL` selects the model (default `gpt-4.1-mini`). Without an API key, a local project-guide fallback is used. Never place the API key in browser JavaScript.

## Web pages

| Path | Purpose |
| --- | --- |
| `/` | Home page |
| `/marketplace.html` | Buy and sell listings |
| `/listing.html?id={uuid}` | Public verified listing details |
| `/car-sharing.html` | Car-sharing vehicles and booking requests |
| `/account.html` | Registration and sign-in |
| `/admin.html` | Administrator dashboard |
| `/rentals.html` | Compatibility redirect to car sharing |

## HTTP API endpoints

All API endpoints use the `/api/v1` prefix unless shown otherwise. Session login uses Spring Security and state-changing browser requests require the CSRF token.

### Accounts and interface

- `POST /api/v1/auth/register` — register an account
- `POST /api/v1/auth/login` — sign in
- `GET /api/v1/auth/me` — current session/account
- `POST /api/v1/auth/logout` — sign out
- `GET /api/v1/auth/csrf` — obtain CSRF token
- `GET /api/v1/ui-messages?lang=en|ru|ky` — localized UI strings
- `POST /api/v1/assistant/messages` — ask the assistant

### Vehicle listings and sellers

- `GET /api/v1/listings` — search/filter/sort verified listings
- `GET /api/v1/listings/{id}` — listing details
- `GET /api/v1/listings/mine` — signed-in seller’s listings
- `GET /api/v1/listings/mine/{id}` — owned listing details
- `POST /api/v1/listings` — submit a listing for review
- `PUT /api/v1/listings/{id}` — update an owned listing
- `DELETE /api/v1/listings/{id}` — archive an owned listing
- `POST /api/v1/listings/{id}/photos` — upload a listing photo (multipart form field `file`)
- `GET /api/v1/listing-photos/{id}` — public photo for a published listing
- `GET /api/v1/seller-profile` and `PUT /api/v1/seller-profile` — read/update own seller profile
- `GET /api/v1/sellers/{id}` — public seller profile
- `POST /api/v1/listings/{id}/inquiries` — contact a seller
- `GET /api/v1/marketplace/inquiries` — seller’s inquiry inbox
- `GET /api/v1/favorites/listings` — current user’s saved listings
- `PUT /api/v1/favorites/listings/{id}` — save a listing
- `DELETE /api/v1/favorites/listings/{id}` — remove a saved listing

### Car sharing and rental reviews

- `GET /api/v1/sharing/vehicles` — list/filter the three sharing vehicles
- `GET /api/v1/sharing/availability?vehicleId={uuid}&startAt={offsetDateTime}&endAt={offsetDateTime}` — check availability
- `GET /api/v1/sharing/favorites` and `POST /api/v1/sharing/favorites/{id}` — read/toggle favorites
- `POST /api/v1/sharing/bookings` — request a booking
- `GET /api/v1/sharing/bookings` — current user’s requests
- `DELETE /api/v1/sharing/bookings/{id}` — cancel an owned request
- `GET /api/v1/rentals/vehicles` — rental vehicle records
- `GET /api/v1/rentals/vehicles/{id}/unavailable` — unavailable rental date ranges
- `POST /api/v1/rentals/bookings`, `GET /api/v1/rentals/bookings`, `DELETE /api/v1/rentals/bookings/{id}` — rental requests/history/cancellation
- `GET /api/v1/rentals/vehicles/{id}/reviews` — published reviews
- `POST /api/v1/rentals/vehicles/{id}/reviews` — submit a review

### Administrator endpoints

These routes require an authenticated administrator account.

- `GET /api/v1/admin/dashboard` — database-backed dashboard statistics
- `GET /api/v1/admin/listings/pending` — pending seller submissions
- `POST /api/v1/admin/listings/{id}/verify` and `POST /api/v1/admin/listings/{id}/reject` — moderate a listing
- `GET /api/v1/admin/inventory/listings` and `POST /api/v1/admin/inventory/listings/{id}/sold` — manage sales inventory
- `GET /api/v1/admin/inventory/rentals` and `PUT /api/v1/admin/inventory/rentals/{id}/rates` — manage rental rates
- `GET /api/v1/admin/inventory/users` and `PUT /api/v1/admin/inventory/users/{id}` — view users and update display name
- `GET /api/v1/admin/inventory/listing-photos/{id}` — view a submitted listing photo
- `GET /api/v1/admin/rentals/bookings/pending` and `POST /api/v1/admin/rentals/bookings/{id}/confirm` — manage rental requests
- `GET /api/v1/admin/sharing/bookings/pending`, `POST /api/v1/admin/sharing/bookings/{id}/confirm`, `POST /api/v1/admin/sharing/bookings/{id}/reject` — manage sharing requests
- `GET /api/v1/admin/rental-reviews/pending` and `POST /api/v1/admin/rental-reviews/{id}/publish|reject` — moderate reviews

## Architecture

Java code follows domain-oriented packages with web controllers/DTOs, application services, persistence repositories, and JPA domain entities. Controllers handle HTTP validation and delegate business operations to services. PostgreSQL relationships are managed by JPA; Flyway migrations are the source of truth for schema evolution. Spring Security protects account-owned and administrative operations.

## GitHub and university submission

The source is ready for a GitHub repository, but this checkout does not contain a GitHub remote. Create an empty repository under your GitHub account, authenticate with GitHub, then add the remote and push the `main` branch. Do not commit `.env` files, passwords, or API keys. The project can also be submitted to the university OCS portal as a ZIP archive.
