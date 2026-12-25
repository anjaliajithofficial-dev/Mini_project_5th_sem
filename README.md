# College Stock & Inventory Management System — README

**A role-based web application for managing stock requests, consolidation, approval, and distribution in an engineering college.**

---

## 1. Project Overview

The **College Stock & Inventory Management System** digitizes the paper-based stock indent (request) process in an engineering college. It replaces manual stock registers with a three-tier workflow: **Departments** raise stock requests, a **middle-level admin (IETW)** consolidates all pending requests into a single merged request, and a **super admin (GSSSR)** approves, partially approves, or rejects the consolidated request. Approved stock is then distributed to departments and tracked as departmental inventory.

The system is a **full-stack Java web application** with a **Spring Boot backend** (REST API, Spring Security, Spring Data JPA) and a **React + Vite frontend** single-page application. The database schema is managed by **Flyway migrations** on **MySQL 8**.

---

## 2. Technology Stack

| Layer | Technology |
|---|---|
| **Backend** | Java 17+, Spring Boot 3.x, Spring MVC, Spring Data JPA, Spring Security |
| **Frontend** | React 18, Vite, React Router, Axios, Bootstrap 5 |
| **Database** | MySQL 8.x (utf8mb4), managed via Flyway |
| **PDF Reports** | iText / custom PDF exporter |
| **Excel/CSV** | Apache POI |
| **Build Tools** | Maven (backend), npm/Vite (frontend) |
| **Scheduling** | Spring `@Scheduled` (backups, cleanup) |

---

## 3. System Architecture

```
college-inventory/
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/college/stock/
│       │   ├── StockApplication.java
│       │   ├── config/          → SecurityConfig, WebConfig, SchedulingConfig
│       │   ├── controller/      → Auth, Department, IETW, Admin, Dashboard, Report, Backup, Notification
│       │   ├── dto/             → LoginRequest, NewRequestDto, AllocationDto, etc.
│       │   ├── entity/          → Request, RequestItem, Item, Department, User, StockTransaction, ...
│       │   ├── enums/           → Role, RequestStatus, TxnType, UserStatus, VisibleStatus, ...
│       │   ├── exception/       → GlobalExceptionHandler, InsufficientStockException, ...
│       │   ├── repository/      → JPA repositories for every entity
│       │   ├── security/        → CurrentUser, CustomUserDetailsService, LoginAttemptService
│       │   ├── service/         → AuthService, RequestService, StockService, AllocationService, ...
│       │   └── util/            → AllocationUtil, ExcelExporter, PdfExporter, RequestStateMachine, ...
│       └── resources/
│           ├── application.yml
│           └── db/migration/
│               └── V1__init.sql
└── frontend/
    ├── package.json
    ├── vite.config.js
    ├── index.html
    └── src/
        ├── main.jsx
        ├── App.jsx
        ├── api/                 → axios, authApi, itemApi, requestApi, reportApi
        ├── context/             → AuthContext, ToastContext
        ├── components/          → Layout, ProtectedRoute, NotificationBell, ...
        └── pages/               → Login, Dashboard, Department pages, IETW pages, Admin pages
```

---

## 4. User Roles & Permissions

The system defines **three roles** with distinct menus and access rules.

### 4.1 DEPARTMENT
- Raise stock requests with one or more item lines.
- View request history (visible status only).
- View “My Stock” (departmental inventory) and issue history.
- Change own password.

### 4.2 IETW (Middle-level Admin)
- View items and categories (read-only for items).
- **Consolidate** all pending department requests into one merged request.
- Record stock transactions: **INWARD**, **RETURN**, **ADJUSTMENT** (cannot post OUTWARD).
- **Distribute and issue** approved stock after GSSSR approval.
- Export reports.

### 4.3 GSSSR (Super Admin)
- Full control over items, categories, and users (activate/deactivate, reset passwords).
- **Approval Desk**: approve, partially approve, or reject consolidated requests.
- Record **all** transaction types, including OUTWARD.
- View activity logs, login history, and audit trails.
- Import/export data (Excel/CSV) and manage backups.

---

## 5. Core Workflow

The system implements a **five-step request lifecycle**.

### Step 1 — Department Creates a Request
A department user selects items and quantities. The request is saved with status `PENDING_IETW`.

### Step 2 — IETW Consolidates Pending Requests
IETW clicks **“Consolidate All Pending Requests”**. The system creates a **single merged request** under the special `ADMIN` department, sums quantities per item, sets the merged request status to `CONSOLIDATED_BY_IETW`, and marks original requests as `CONSOLIDATED`. The IDs of the source requests are stored in `source_request_ids`.

### Step 3 — GSSSR Reviews and Decides
GSSSR opens the **Approval Desk** and chooses one of three decisions:
- **Approve** → `APPROVED_BY_GSSSR`
- **Partially Approve** → `PARTIALLY_APPROVED_BY_GSSSR` (per-line quantities)
- **Reject** → `REJECTED_BY_GSSSR`; original requests return to `PENDING_IETW`

Departments **never see “Rejected”** — they always see the simplified **“Pending”** status.

### Step 4 — IETW Distributes and Issues Stock
IETW opens the **Distribution Desk**. The system proposes a proportional split of approved quantities across source departments using the **largest-remainder method** (whole numbers). IETW may adjust the split before issuing. On issue:
- Central stock decreases via an `OUTWARD` transaction.
- Each department’s inventory increases.
- Merged request becomes `ISSUED` or `PARTIALLY_ISSUED`.

### Step 5 — Department Sees Stock
The department views **“My Stock”** and sees the issued quantities.

### Status Visibility Mapping (Departments)

| Stored Status | Department Sees |
|---|---|
| `PENDING_IETW`, `CONSOLIDATED_BY_IETW`, `CONSOLIDATED`, `REJECTED_BY_GSSSR` | **Pending** |
| `APPROVED_BY_GSSSR`, `PARTIALLY_APPROVED_BY_GSSSR` | **Approved** |
| `PARTIALLY_ISSUED` | **Partially Issued** |
| `ISSUED` | **Issued** |

---

## 6. Database Schema (Key Tables)

The schema is defined in `backend/src/main/resources/db/migration/V1__init.sql`.

| Table | Purpose |
|---|---|
| `departments` | Departments (CSE, ECE, AIML, etc.) plus the special `ADMIN` department. |
| `users` | Accounts with role, department, status, and password hash. |
| `categories` | Item categories (e.g., Stationery, Lab Equipment). |
| `items` | Central stock with code, name, quantity, unit price, minimum stock, location. |
| `stock_transactions` | Ledger of every INWARD/OUTWARD/RETURN/ADJUSTMENT with before/after quantities. |
| `stock_book` | Balance snapshots used by the Stock Book PDF report. |
| `requests` | Request header: status, purpose, remarks, `source_request_ids`, IETW/GSSSR processing fields. |
| `request_items` | Line items: requested, IETW-recommended, GSSSR-approved, and issued quantities. |
| `request_sources` | Links merged requests to their source requests. |
| `department_inventory` | Stock held by each department (department + item composite key). |
| `notifications` | In-app notifications for workflow events. |
| `activity_logs` | Audit trail of user actions with IP and timestamp. |
| `login_history` | Login attempts (success/failure, IP, user agent). |
| `backup_logs`, `import_export_logs`, `pdf_export_logs` | Operational audit records. |

---

## 7. Stock Transaction Rules

All stock changes go through a single transactional service method (`StockService.record`) that:
1. Locks the item row (`PESSIMISTIC_WRITE`).
2. Refuses to let stock go below zero (`InsufficientStockException`).
3. Writes a `stock_transactions` row with `previous_quantity` and `new_quantity`.
4. Writes a corresponding `stock_book` entry with inward/outward quantities and balance.

| Rule | Detail |
|---|---|
| **Transaction types** | `INWARD`, `OUTWARD`, `RETURN`, `ADJUSTMENT` |
| **IETW restriction** | IETW **cannot** post `OUTWARD` |
| **ADJUSTMENT sign** | May be positive or negative |
| **Quantities** | Whole numbers; prices retain two decimal places |

---

## 8. Security

- **Password hashing**: BCrypt via `PasswordEncoder`.
- **Session management**: `HttpSessionSecurityContextRepository` persists the authentication in the HTTP session after login.
- **Role checks**: `@PreAuthorize` on service/controller methods; user status and role re-validated on every request.
- **Login attempt throttling**: `LoginAttemptService` tracks failed attempts per IP and locks out after a configurable threshold.
- **Audit logging**: `AuditService` records every login (success/failure), request consolidation, GSSSR decision, and stock transaction with user, action, details, IP, and timestamp.
- **Cookie security**: HttpOnly + SameSite cookies; CSRF enabled for browser forms.
- **Directory protection**: `uploads/` and `backups/` are blocked from direct web access.

---

## 9. Reports, Import/Export & Backups

### PDF Reports
- Request indent (per request)
- Stock book (filtered by item and date range)
- Monthly report (current month, last 3/6 months, or custom range)
- Excel import log and PDF export log (GSSSR only)

### Excel/CSV
- **Import**: columns in order — `code, name, category, quantity, unit, price, min, location, description`. Header row expected. **New items** are created with `quantity = 0`, then an `INWARD` transaction is recorded so the stock ledger reconciles. Existing item codes are **skipped** (idempotent re-import).
- **Export**: stock, categories, and all requests as `.xlsx` or `.csv`.

### Backups
- **Manual (GSSSR)**: creates a timestamped `.sql` dump and a `.zip` of `uploads/`. Only `.sql` and `.zip` files are served, and only to an authenticated GSSSR user.
- **Scheduled**: daily automatic backup via Spring `@Scheduled`, with a log file. The GSSSR dashboard shows the last successful backup time.

---

## 10. Local Development Setup

### Prerequisites
- Java 17+ (JDK)
- Maven 3.8+
- MySQL 8.x (WAMP, XAMPP, or standalone)
- Node.js 18+ and npm

### 10.1 Create the Database

```sql
CREATE DATABASE stock_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'stock_app'@'localhost' IDENTIFIED BY 'StockPass123!';
GRANT ALL PRIVILEGES ON stock_management.* TO 'stock_app'@'localhost';
FLUSH PRIVILEGES;
```

### 10.2 Backend Configuration

Edit `backend/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: "jdbc:mysql://localhost:3306/stock_management?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
    username: ${DB_USERNAME:stock_app}
    password: ${DB_PASSWORD:StockPass123!}
  jpa:
    hibernate:
      ddl-auto: validate   # use "update" during initial development
  flyway:
    enabled: true
```

### 10.3 Start the Backend

```powershell
cd backend
$env:SPRING_PROFILES_ACTIVE = "dev"
$env:DB_USERNAME = "stock_app"
$env:DB_PASSWORD = "StockPass123!"
mvn spring-boot:run "-Dspring-boot.run.fork=false"
```

Wait for `Tomcat started on port(s): 8080 (http)`.

### 10.4 Start the Frontend

```powershell
cd frontend
npm install
npm run dev
```

The Vite proxy forwards `/api` to `http://localhost:8080`. Open **http://localhost:5173**.

### 10.5 Seeded Users

The data seeder creates the following accounts on first startup:

| Role | Email | Password |
|---|---|---|
| GSSSR | `gsssr@college.test` | `password` |
| IETW | `ietw@college.test` | `password` |
| DEPARTMENT (CSE) | `cse@college.test` | `password` |
| DEPARTMENT (ECE) | `ece@college.test` | `password` |
| DEPARTMENT (AIML) | `aiml@college.test` | `password` |

---

## 11. End-to-End Verification

1. Log in as `cse@college.test` → **New Request** → add an item → submit. History shows **Pending**.
2. Log in as `ietw@college.test` → **Consolidate** → click **Consolidate**.
3. Log in as `gsssr@college.test` → **Approval Desk** → **Review** → **Approve**.
4. Log in as `ietw@college.test` → **Distribution** → **Distribute**.
5. Log in as `cse@college.test` → **My Stock** → issued quantities appear.

---

## 12. Known Limitations & Future Work

| Limitation | Current Behavior |
|---|---|
| **Merged request link** | `source_request_ids` is a comma-separated string on the `requests` table. A separate `request_sources` link table exists in the schema and can be adopted for stricter referential integrity. |
| **Import ledger** | Imported items now create an `INWARD` transaction (an improvement over the original PHP system). Re-importing an existing code is a no-op. |
| **SPA vs. server-rendered** | The frontend is a React SPA; the original PHP system was server-rendered. Both follow the same API-driven workflow. |

---

## 13. License

This project is developed as a 5th-semester mini project. Add a `LICENSE` file (MIT or Apache-2.0) if the repository is made public.
