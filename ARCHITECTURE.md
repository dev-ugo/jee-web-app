# Architecture de l'application — Gestion Scolarité (Java EE)

L'application suit une **architecture MVC en couches** stricte avec séparation des responsabilités par interfaces (`Controller → Service → Repository/DAO → Base MariaDB`), sans logique métier dans les vues JSP.

## Vue d'ensemble

```mermaid
flowchart TB
    browser["Navigateur Web"]

    subgraph tomcat["Apache Tomcat 9 · /student-web"]
        direction TB
        subgraph filters["Filtres transversaux (web.xml)"]
            sec["SecurityFilter<br/>CSP, CSRF, Cookies"]
            auth["AuthFilter<br/>HttpSession & RBAC ADMIN/USER"]
        end

        subgraph web["student-web · Couche Présentation (MVC)"]
            ctrl["Contrôleurs @WebServlet<br/>Auth, Student, Chambre, Livre, UV, Inscrit, Admin"]
            views["Vues JSP (WEB-INF/views)<br/>100% JSTL / EL · PRG"]
        end

        subgraph core["student-core · Métier & Persistance"]
            svc["Services métier (interfaces + impls)<br/>Validation, capacités, cascades, PBKDF2"]
            dao["Repositories (interfaces + JDBC)<br/>PreparedStatement & transactions"]
            conn["DatabaseConnection & Initializer"]
        end

        sec --> auth --> ctrl
        ctrl --> svc --> dao --> conn
        ctrl -->|Forward / PRG Redirect| views
    end

    db[("MariaDB 10.11 · Base ecole<br/>chambre, eleve, livre, livre_historique,<br/>uv, inscrit, utilisateur")]

    browser -->|HTTP/HTTPS| sec
    conn <-->|JDBC| db
    views -->|HTML / CSV| browser
```

## Modèle relationnel & Cascades

```mermaid
erDiagram
    CHAMBRE ||--o{ ELEVE : "no (ON UPDATE CASCADE / ON DELETE SET NULL)"
    ELEVE ||--o{ LIVRE : "eleve_num (ON UPDATE CASCADE / ON DELETE SET NULL)"
    LIVRE ||--o{ LIVRE_HISTORIQUE : "cote (ON UPDATE CASCADE / ON DELETE CASCADE)"
    ELEVE ||--o{ LIVRE_HISTORIQUE : "eleve_num (ON UPDATE CASCADE / ON DELETE SET NULL)"
    ELEVE ||--o{ INSCRIT : "eleve_num (ON UPDATE CASCADE / ON DELETE CASCADE)"
    UV ||--o{ INSCRIT : "code (ON UPDATE CASCADE / ON DELETE CASCADE)"
```

## Routes principales (`/student-web`)

| Domaine | Routes | Accès |
| --- | --- | --- |
| **Public / Auth** | `/`, `/login`, `/register`, `/logout`, `/preferences` | Public (sauf `/logout`, `/preferences` authentifiés) |
| **Élèves** | `GET /students`, `/students/detail`, `/students/search` | `USER`, `ADMIN` |
| **Élèves (écriture)** | `/students/new`, `/students/edit`, `/students/update`, `/students/delete` | `ADMIN` uniquement |
| **Chambres** | `GET /chambres`, `/chambres/detail` | `USER`, `ADMIN` |
| **Chambres (écriture)** | `/chambres/new`, `/chambres/edit`, `/chambres/delete`, `/chambres/assign`, `/chambres/release` | `ADMIN` uniquement |
| **Livres** | `GET /livres`, `/livres/detail`, `POST /livres/borrow`, `/livres/return` | `USER`, `ADMIN` |
| **Livres (catalogue)** | `/livres/new`, `/livres/edit`, `/livres/delete` | `ADMIN` uniquement |
| **UV** | `GET /uvs`, `/uvs/detail` | `USER`, `ADMIN` |
| **UV (écriture)** | `/uvs/new`, `/uvs/edit`, `/uvs/delete` | `ADMIN` uniquement |
| **Inscriptions** | `GET /inscrits` | `USER`, `ADMIN` |
| **Inscriptions (écriture)** | `/inscrits/new`, `/inscrits/edit`, `/inscrits/delete` | `ADMIN` uniquement |
| **Administration** | `/admin`, `/admin/users*`, `/admin/cascade`, `/admin/export` | `ADMIN` uniquement |

## Cycle d'interaction (PRG)

1. Toutes les mutations (`POST`) valident le jeton CSRF en session (`SecurityFilter`) et les droits d'accès (`AuthFilter`).
2. En cas de succès, le contrôleur stocke un message flash en session (incluant le rapport de cascade si applicable) et renvoie un `302 Redirect` (Post-Redirect-Get) afin d'éliminer tout risque de double soumission lors d'un rafraîchissement.
3. En cas d'erreur de validation métier (`BusinessException`), la requête est transmise en `forward` au formulaire en conservant les valeurs saisies et en affichant un message clair.
4. Les erreurs HTTP (`400`, `403`, `404`, `405`, `500`) et exceptions imprévues sont interceptées via `web.xml` vers `WEB-INF/views/error.jsp` sans exposer de trace interne.
