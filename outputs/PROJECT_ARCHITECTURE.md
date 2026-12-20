# Mercedes-Benz Marketplace architecture

## Overview

The project is a Spring Boot application using Java 21, Maven, Spring Data JPA, PostgreSQL and Thymeleaf. HTML, CSS and JavaScript provide the responsive interface. Flyway manages database migrations.

## Components

| Package | Responsibility |
| --- | --- |
| `home` | Renders the homepage using the featured rental records. |
| `marketplace` | Manages sales listings, photos, seller profiles and inquiries. |
| `rentals` | Provides the three vehicle records, booking requests, availability, pricing and rental reviews. |
| `favorites` | Saves and removes marketplace listing favorites. |
| `account` | Handles registration and account sessions. |
| `admin` | Provides dashboard statistics and listing, rental and user management. |
| `assistant` | Connects the chat interface to a configurable AI provider. |
| `config` | Holds application configuration and shared exception handling. |

Each feature groups its domain entities, repositories, services and web controllers. Controllers delegate business operations to services. Repositories provide PostgreSQL persistence.

## Presentation

`templates/home.html` is the Thymeleaf homepage. `static` contains the marketplace, listing, rental, account and admin pages. Shared CSS provides themes and responsive layouts. JavaScript connects forms and controls to application endpoints. Message bundles supply English, Russian and Kyrgyz text.

## Data

Sales listings store vehicle information independently from the rental inventory. Rental bookings and reviews reference rental vehicles. Favorites reference sales listings. Historical catalog tables remain for compatibility with existing databases and are unused by the application.

## Verification

See [Implementation guide](IMPLEMENTATION_GUIDE.md) for routes, setup and feature checks.
