# School Management — Java EE Web Application

A **Java EE** web application for managing school operations: **Students**, **Residence Rooms**, **Library Books & Loan History**, **Courses**, **Enrollments & Grades**, **Role-Based Authentication (Sessions & Cookies)**, **Cascade Mode**, and an **Admin Dashboard**.

- Detailed architecture: [ARCHITECTURE.md](ARCHITECTURE.md)

---

## Key Features

- **Students**: Full CRUD, multi-criteria search, room filtering, sorting, complete student profile (assigned room, borrowed books, course enrollments, and computed grade average), plus cascade renames and deletes.
- **Rooms**: Full CRUD, capacity and occupancy tracking, student assignment / transfer / release without exceeding capacity or duplicating assignments, and `ON UPDATE CASCADE` / `ON DELETE SET NULL` rules.
- **Library Books**: Full CRUD, live *Available* / *Borrowed* status, atomic borrowing preventing concurrent double-loans, returns, and persistent loan history (`book_loans`).
- **Courses**: Full CRUD (code, title, hours, ECTS credits, capacity, coordinator), course roster, and bidirectional links with student profiles.
- **Enrollments**: Student-course enrollment with duplicate and capacity checks, grading out of 20, statuses (`ENROLLED`, `PASSED`, `FAILED`, `CANCELLED`), combined filters, and unenrollment.
- **Sessions & Cookies**:
  - Secure sign-in, registration, and sign-out (`HttpSession`, PBKDF2-HMAC-SHA256 hashing, session ID rotation on login, full session invalidation on logout, 30-minute timeout).
  - `HttpOnly` + `SameSite=Strict` cookies: username memory (`school_remember_user`, 7 days), last-visit timestamp (`school_last_visit`, 30 days), display density preference (`school_density`, 30 days), and preferred sort (`school_sort`, 30 days).
- **Cascade Mode & Referential Integrity**:
  - InnoDB foreign key rules (`ON UPDATE CASCADE`, `ON DELETE CASCADE`, `ON DELETE SET NULL`) paired with Java business-layer reporting (`CascadeType`, `CascadeReport`).
  - Live primary-key renaming propagated in cascade directly from edit forms with an affected-record summary.
  - Dedicated `/admin/cascade` audit page displaying real-time orphan and over-capacity counters.
- **Admin Area (`/admin`)**:
  - Global dashboard across all entities, room occupancy, course fill rates, and recent library activity.
  - User account and role management (`ADMIN` / `USER`) with protection against removing or disabling the last active administrator.
  - Strict access control via `AuthFilter` (anonymous redirect to `/login`, HTTP `403` for standard users on admin routes).
  - Formula-safe CSV exports for every entity.

---

## Quick Start (Docker)

Prerequisites: **Docker** and **Docker Compose** (ports `8080` and `8889` available).

```bash
cp .env.example .env
# Set DB_PASSWORD and DB_ROOT_PASSWORD in .env
docker compose up -d --build --wait
```

Open **http://localhost:8080/school/** (Servlet demo: http://localhost:8080/demo/).

### Demo Accounts (`dev` profile)

| Role | Username | Password | Permissions |
| --- | --- | --- | --- |
| **Administrator** | `admin` | `Admin123!` | Full CRUD, cascades, `/admin` dashboard, user management, CSV exports |
| **Standard User** | `user` | `User123!` | Read access, search, book borrow/return, cookie preferences (`/admin` returns 403) |

Stop without deleting database data:
```bash
docker compose down
```

---

## Project Structure

Strict one-way dependency: `web/` → `core/` (`core/` compiles with zero Servlet API dependencies).

```text
.
├── core/         # Domain entities, JDBC repositories, PBKDF2 security, business services, tests
├── web/          # Servlet controllers, SecurityFilter & AuthFilter, JSP views, CSS/assets
├── demo/         # Standalone HelloServlet demonstration and XSS regression test
├── database/     # InnoDB schema with cascade constraints and demo seed data (schema.sql)
├── lib/          # MySQL/MariaDB JDBC driver
├── scripts/      # Local build, WAR packaging, run, and test scripts
└── server/       # Embedded Apache Tomcat 9 runtime
```

---

## Local Development, WAR Packaging, Javadoc & Tests

```bash
# Build core, web, and demo modules (JDK 17+)
bash scripts/app.sh build

# Package deployable WAR archives (.runtime/dist/school.war, .runtime/dist/demo.war)
bash scripts/app.sh package

# Run Tomcat locally (requires .env)
bash scripts/app.sh start

# Run offline unit tests + servlet XSS test + MariaDB JDBC/cascade integration tests
bash scripts/test.sh

# Run offline tests only (no database required)
UNIT_ONLY=1 bash scripts/test.sh

# Generate warning-free Javadoc
javadoc -quiet -Xdoclint:all -d .runtime/javadoc \
  -classpath server/tomcat/lib/servlet-api.jar \
  @.runtime/sources.txt @.runtime/demo-sources.txt
```
