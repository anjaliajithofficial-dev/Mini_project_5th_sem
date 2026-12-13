# College Stock Portal (Java)

Spring Boot 3 / Java 17 stock request and inventory backend. The project uses MySQL, Flyway migrations, JPA, and session-based authentication.

## Start locally

1. Install JDK 17+, Maven 3.8+, and MySQL 8+. Node.js is not required: the user interface is served by Spring Boot/Thymeleaf.
2. Create an empty database: `CREATE DATABASE college_stock_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`
3. Configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` if your local MySQL settings differ from the defaults in `backend/src/main/resources/application.yml`.
4. From the repository root, run `mvn -f backend/pom.xml spring-boot:run` (on Windows use `mvn.cmd` if `mvn` is not on PATH).
5. Open the Java web portal at `http://localhost:8080/login`. The REST API is under `http://localhost:8080/api`.

Flyway creates the schema and demonstration accounts on the first run. Demo accounts are `gsssr@college.test`, `ietw@college.test`, and `cse@college.test`; initial password is `password`.

## Implemented API

- `POST /api/auth/login`, `POST /api/auth/logout`
- Department: `POST/GET /api/department/requests`, `GET /api/department/inventory`
- IETW: `GET /api/ietw/pending`, `POST /api/ietw/consolidate`, `POST/GET /api/ietw/transactions`, `GET/POST /api/ietw/distribution`
- GSSSR approvals: `GET /api/ietw/approvals`, `POST /api/ietw/approvals/{id}`
- GSSSR administration: `GET/POST /api/admin/items`, `PUT/DELETE /api/admin/items/{id}`, `GET/POST /api/admin/categories`, `GET/POST /api/admin/users`, `GET /api/admin/departments`
- Shared: `GET /api/dashboard`, `GET /api/notifications`, `GET /api/notifications/unread-count`, `POST /api/notifications/read-all`
- Reports: `GET /api/reports/stock.csv`, `/api/reports/transactions.csv`, `/api/reports/requests.csv`
- Audit (GSSSR): `GET /api/admin/logs`, `/api/admin/import-export-logs`

JSON quantities are whole numbers. Prices use two decimal places. IETW cannot post `OUTWARD` or `ADJUSTMENT` transactions. All workflow writes use database transactions, and stock changes write both transaction and stock-book records.

## Workflow outline

1. A department user creates a request with item IDs, whole-number quantities, purpose, and optional justification.
2. IETW consolidates pending requests into one ADMIN request.
3. GSSSR approves, partially approves (map `approvedQty` keys to consolidated request item IDs), or rejects it.
4. IETW distributes approved quantities using `requestItemId`, `departmentId`, and `quantity` allocation lines. Issuing reduces central stock and increases department inventory. Allocations cannot exceed either approved quantities or the department's source request.

## Build

Run `mvn -f backend/pom.xml package`. MySQL must be running and the database must exist for the application to start. Store database credentials in environment variables for non-local use.

## Java-only structure

`backend` is the complete application: Spring Boot services/controllers, JPA/MySQL persistence, security, and Thymeleaf HTML templates. The old React prototype is not required to run the portal. Do not run `npm install` or `npm run dev`.

The repository includes the core request, stock, approval, catalog, user, notification, audit, CSV-reporting, and backup APIs. PDF/XLSX formatting and advanced dashboard visualisations remain extension points and are documented in the source rather than being silently presented as complete.
