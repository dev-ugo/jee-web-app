# Application Architecture — School Management (Java EE)

The application follows a strict **layered MVC architecture** decoupled via interfaces (`Controller → Service → Repository/DAO → MariaDB`), with zero business logic or scriptlets in JSP views.

## Overview

```mermaid
flowchart TB
    browser["Web Browser"]

    subgraph tomcat["Apache Tomcat 9 · /school"]
        direction TB
        subgraph filters["Cross-Cutting Filters (web.xml)"]
            sec["SecurityFilter<br/>CSP, CSRF, Cookies"]
            auth["AuthFilter<br/>HttpSession & RBAC ADMIN/USER"]
        end

        subgraph web["web/ · Presentation Layer (MVC)"]
            ctrl["@WebServlet Controllers<br/>Auth, Student, Room, Book, Course, Enrollment, Admin"]
            views["JSP Views (WEB-INF/views/*)<br/>100% JSTL / EL · PRG"]
        end

        subgraph core["core/ · Business & Persistence Layer"]
            svc["Services (Interfaces + Impls)<br/>Validation, Capacity, Cascades, PBKDF2"]
            dao["Repositories (Interfaces + Jdbc*Dao)<br/>PreparedStatement & Transactions"]
            conn["DatabaseConnection & DatabaseInitializer"]
        end

        sec --> auth --> ctrl
        ctrl --> svc --> dao --> conn
        ctrl -->|Forward / PRG Redirect| views
    end

    db[("MariaDB 10.11 · school<br/>rooms, students, books, book_loans,<br/>courses, enrollments, users")]

    browser -->|HTTP/HTTPS| sec
    conn <-->|JDBC| db
    views -->|HTML / CSV| browser
```

## Relational Model & Cascades

```mermaid
erDiagram
    ROOMS ||--o{ STUDENTS : "room_number (ON UPDATE CASCADE / ON DELETE SET NULL)"
    STUDENTS ||--o{ BOOKS : "borrower_number (ON UPDATE CASCADE / ON DELETE SET NULL)"
    BOOKS ||--o{ BOOK_LOANS : "book_call_number (ON UPDATE CASCADE / ON DELETE CASCADE)"
    STUDENTS ||--o{ BOOK_LOANS : "student_number (ON UPDATE CASCADE / ON DELETE SET NULL)"
    STUDENTS ||--o{ ENROLLMENTS : "student_number (ON UPDATE CASCADE / ON DELETE CASCADE)"
    COURSES ||--o{ ENROLLMENTS : "course_code (ON UPDATE CASCADE / ON DELETE CASCADE)"
```

## Main Routes (`/school`)

| Area | Routes | Access |
| --- | --- | --- |
| **Public / Auth** | `/`, `/login`, `/register`, `/logout`, `/preferences` | Public (`/logout`, `/preferences` authenticated) |
| **Students (read)** | `GET /students`, `/students/detail`, `/students/search` | `USER`, `ADMIN` |
| **Students (write)** | `/students/new`, `/students/edit`, `/students/delete` | `ADMIN` only |
| **Rooms (read)** | `GET /rooms`, `/rooms/detail` | `USER`, `ADMIN` |
| **Rooms (write)** | `/rooms/new`, `/rooms/edit`, `/rooms/delete`, `/rooms/assign`, `/rooms/release` | `ADMIN` only |
| **Books (loans)** | `GET /books`, `/books/detail`, `POST /books/borrow`, `/books/return` | `USER`, `ADMIN` |
| **Books (catalog)** | `/books/new`, `/books/edit`, `/books/delete` | `ADMIN` only |
| **Courses (read)** | `GET /courses`, `/courses/detail` | `USER`, `ADMIN` |
| **Courses (write)** | `/courses/new`, `/courses/edit`, `/courses/delete` | `ADMIN` only |
| **Enrollments (read)** | `GET /enrollments` | `USER`, `ADMIN` |
| **Enrollments (write)** | `/enrollments/new`, `/enrollments/edit`, `/enrollments/delete` | `ADMIN` only |
| **Administration** | `/admin`, `/admin/users*`, `/admin/cascade`, `/admin/export` | `ADMIN` only |

## Request & PRG Lifecycle

1. Every mutation (`POST`) validates the session CSRF token (`SecurityFilter`) and user permissions (`AuthFilter`).
2. On success, the controller stores a one-time flash message in session (including any cascade impact summary) and sends an HTTP `302 Redirect` (Post-Redirect-Get) to prevent accidental duplicate form submissions on refresh.
3. On business validation failure (`BusinessException`), the controller forwards back to the form view with user inputs preserved and a clear error message.
4. HTTP errors (`400`, `403`, `404`, `405`, `500`) and unhandled exceptions are routed via `web.xml` to `/WEB-INF/views/error.jsp` without leaking internal stack traces.
