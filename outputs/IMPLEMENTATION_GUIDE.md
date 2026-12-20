# Implementation guide

## Home and navigation

`HomeController` renders `templates/home.html` with Thymeleaf. `RentalService.homepageVehicles()` loads the two featured vehicles from the rental inventory. Their links open the matching rental cards.

Open `/` and follow either featured vehicle link. Navigation provides access to the marketplace, Buy, Rent, Account and Admin.

## Marketplace and sellers

`MarketplaceService` coordinates listing creation, edits, verification and search. `ListingPhotoService` stores uploaded photos in PostgreSQL. `SellerProfileService` manages seller contact profiles. `MarketplaceInquiryService` handles customer inquiries.

Open `/marketplace-hub.html`, then Buy. Sign in to submit a listing and upload photos. An administrator can approve it from `/admin.html`. Verified listings can be filtered, sorted and saved as favorites. Open a listing to inspect its details or calculate an estimated total.

## Rentals

`RentalService` calculates quotes, tracks requests and checks confirmed bookings for date conflicts. `RentalReviewService` manages rental reviews and moderation. The rental screen contains the S 63 W222, G 63 W463A and V-Class W447 custom luxury conversion.

Open `/rentals.html`, choose dates and request a booking while signed in. An administrator can confirm a request. Check the booking history and calendar afterward. Prices and delivery fees are project sample rates.

## Administration and assistant

`AdminDashboardService` provides database counts. `AdminInventoryService` manages rental rates and sales listings. The dashboard exposes moderation queues. `AssistantService` uses the `AssistantProvider` interface, with `OpenAiAssistantProvider` as the optional external integration.

Open `/admin.html` with an administrator account. For assistant replies, configure `OPENAI_API_KEY` in the application environment and restart it. Chat messages are kept in the current page session.

## Database and languages

Flyway migrations in `src/main/resources/db/migration` evolve the PostgreSQL schema. The message bundles in `src/main/resources/messages*.properties` supply English, Russian and Kyrgyz interface text. User submissions remain in their original language.

Historical catalog and configuration tables remain in the database for existing installations. The application no longer uses them. Earlier Flyway migrations remain available so existing databases can start normally.

## Build and verification

Start PostgreSQL as described in the root README, then run `mvn clean package` and `mvn spring-boot:run`. Open the URL printed by Spring Boot. In IntelliJ IDEA, open `pom.xml` as a Maven project and run the Spring Boot application with the same database settings.
