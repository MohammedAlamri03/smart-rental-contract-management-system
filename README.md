# Smart Rental Contract Management System

Diploma project - web system for landlords to manage properties, tenants, contracts and payments.

## Before running: PostgreSQL
1. Install PostgreSQL and create the database once (pgAdmin or psql):  `CREATE DATABASE smart_rental;`
2. Open `src/main/resources/application.yaml` and put YOUR PostgreSQL username and password under `datasource`.
3. The tables are created by Flyway when the app starts (folder `src/main/resources/db/migration`):
   - `V1__create_tables.sql`: all the tables (landlords, properties, units, tenants, contracts, payments, expenses)
   - `V2__payment_state.sql`: adds the payment state (automatic / paid / late / postponed)
   Flyway runs each file only once and remembers it, so the data is kept.
4. There are no ready accounts: open http://localhost:8080/register and create one.

## Run in IntelliJ IDEA
1. File > Open > choose this folder (the one that has `pom.xml`) > Open as Project.
2. Wait until Maven finishes downloading (progress bar at the bottom).
3. Make sure the JDK is 17 or newer: File > Project Structure > Project > SDK.
4. Open `src/main/java/.../Application.java` and press the green Run button.
5. Open http://localhost:8080

## Pages (5)
| Page | Link | What it does |
|---|---|---|
| Home | http://localhost:8080/ | Key numbers and "Needs attention" (late payments, payments due soon, contracts ending) |
| Properties | http://localhost:8080/properties | Buildings with their units, single properties. Each unit shows its tenant, rent and end date |
| Payments | http://localhost:8080/payments | All payments, filter by status. On its due date a payment counts as paid automatically; the landlord can edit any payment (paid / late / postponed / automatic, amounts, dates) |
| Reports | http://localhost:8080/reports | Income, expenses and net income, per property, and the expenses list |
| Settings | http://localhost:8080/settings | Profile, reminder days, password |

Main flow: **add a property (and its units) -> click "Rent out" on a unit -> one form creates the tenant, the contract and the payment schedule.**

## Arabic / English
- Texts are in `src/main/resources/messages.properties` (English) and `messages_ar.properties` (Arabic).
- In the HTML: `th:text="#{nav.home}"`. The language button in the top bar adds `?lang=en` or `?lang=ar` (see `WebConfig.java`).
- Arabic pages are right-to-left (`dir="rtl"`); the CSS uses `inline-start / inline-end` so it works in both directions.

## Notes
- All data is saved in PostgreSQL. Hibernate only checks the tables (`ddl-auto: validate`); Flyway creates them.
- Login: Spring Security with sessions. Visitors see only the public welcome page.
  Each landlord sees only their own data. The session lasts until "Log out" (see application.yaml).
  Passwords are stored as BCrypt hashes. New landlords can create an account at /register
  (username, email, phone, password). Accounts are saved in PostgreSQL.
- Uploaded contract documents are saved in `uploads/contracts` and property photos in `uploads/properties` (created automatically).
- Contract status and unit occupancy are calculated automatically from the contract dates.
- The bell in the top bar shows how many reminders need attention.

## Technology
Java 17, Spring Boot 3.5, Spring Security, Spring Data JPA, Flyway, PostgreSQL, Thymeleaf, HTML, CSS, JavaScript, Maven.
