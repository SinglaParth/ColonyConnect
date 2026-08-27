# ColonyConnect

ColonyConnect is a full-stack residential community management platform for
communities, buildings, residents, complaints, announcements, visitors, and
maintenance requests.

It models the core hierarchy:

```text
Community
    └── Building
            └── Residents
```

The application provides JWT-authenticated APIs and a role-aware React
interface for five roles:

- **SUPER_ADMIN**: platform-wide administration.
- **COMMUNITY_ADMIN**: administration within an assigned community.
- **BUILDING_ADMIN**: administration within an assigned building.
- **RESIDENT**: access to personal complaints, announcements, visitors, and
  maintenance requests.
- **SECURITY_GUARD**: visitor operations and relevant community information.

## Features

### Authentication and security

- User registration and login
- JWT authentication for protected API requests
- BCrypt password hashing
- Role-based authorization
- Current-user endpoint and protected frontend routes

### Community and building management

- Community CRUD
- Building CRUD
- Community-to-building relationship validation
- Scope-aware administrative access

### Resident management

- Resident creation, listing, update, and removal
- Residents reuse the existing `User` model with the `RESIDENT` role
- Community and building assignment validation

### Complaints

- Create and view complaints
- Resident-specific complaint access
- Administrative status updates
- Community and building filtering

### Announcements

- Community-wide announcements
- Optional building-specific targeting
- Community/building relationship validation
- Role-aware administrative management
- Resident and security-guard scoped views

### Visitors

- Visitor registration with optional resident host
- Community, building, and host validation
- Visitor lookup and scoped resident views
- Lifecycle workflow:
  `EXPECTED -> CHECKED_IN -> CHECKED_OUT`
  or `EXPECTED -> REJECTED`
- Check-in, check-out, reject, and authorized deletion

### Maintenance requests

- Resident request creation and editing
- Categories and priorities
- Administrative assignment/status workflow
- Resident cancellation when permitted
- Statuses: `OPEN`, `ASSIGNED`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`

### Dashboard

- Role-aware dashboard statistics
- Community, building, complaint, visitor, announcement, and maintenance
  summaries appropriate to the authenticated user

## Tech stack

| Layer | Technology |
|---|---|
| Backend language | Java 21 |
| Backend framework | Spring Boot 4.1.1 |
| API | Spring MVC REST |
| Database | PostgreSQL |
| Persistence | Spring Data JPA / Hibernate |
| Security | Spring Security |
| Authentication | JSON Web Tokens (JJWT) |
| Password security | BCrypt |
| Frontend | React 18 |
| Frontend routing | React Router |
| HTTP client | Axios |
| Frontend build tool | Vite |
| Backend build tool | Maven |

## Architecture

```text
React + Axios
      ↓
REST Controllers
      ↓
Services (business rules and scope checks)
      ↓
Spring Data Repositories
      ↓
PostgreSQL
```

DTOs keep API payloads separate from JPA entities. Spring Security validates
JWTs and applies role-based endpoint authorization, while services enforce
relationship and data-scope rules.

## Project structure

```text
Colony_Connect/
├── backend/
│   ├── src/main/java/com/colonyconnect/colonyconnect/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── exception/
│   │   ├── model/
│   │   ├── repository/
│   │   ├── security/
│   │   └── service/
│   ├── src/main/resources/application.properties
│   └── pom.xml
├── frontend/
│   ├── src/api/
│   ├── src/components/
│   ├── src/context/
│   ├── src/layouts/
│   ├── src/pages/
│   ├── src/services/
│   ├── package.json
│   └── index.html
├── docs/
├── .gitignore
└── README.md
```

## Prerequisites

- Java 21
- PostgreSQL
- Node.js 18 or newer
- npm

Create a PostgreSQL database named `colonyconnect`, then configure the
environment variables shown in
[`backend/.env.example`](backend/.env.example). Spring Boot reads these
variables from the process environment; it does not automatically load a
`.env` file.

For the frontend, copy
[`frontend/.env.example`](frontend/.env.example) to a local environment file
or export `VITE_API_URL` before starting Vite.

## Running locally

### Backend

```powershell
cd backend
$env:DB_URL="jdbc:postgresql://localhost:5432/colonyconnect"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your-local-postgres-password"
$env:JWT_SECRET="replace-with-a-long-random-secret"
.\mvnw.cmd spring-boot:run
```

The API starts at `http://localhost:8080`.

### Frontend

```powershell
cd frontend
npm install
$env:VITE_API_URL="http://localhost:8080"
npm run dev
```

The frontend starts at `http://localhost:3000`.

## Verification

Run backend tests:

```powershell
cd backend
.\mvnw.cmd test
```

Create a frontend production build:

```powershell
cd frontend
npm run build
```

## Render deployment

The repository includes a [`render.yaml`](render.yaml) Blueprint for the
PostgreSQL database, Spring Boot web service, and Vite static site. In Render,
create a new Blueprint from this repository and provide these prompted values:

- `JWT_SECRET`: a long, randomly generated secret (never commit it).
- `CORS_ALLOWED_ORIGINS`: the deployed frontend URL, such as
  `https://colonyconnect-frontend.onrender.com`.
- `VITE_API_URL`: the deployed backend URL, such as
  `https://colonyconnect-backend.onrender.com`.

The Blueprint maps the managed database connection, username, and password to
the existing `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` variables. Render's
database connection string is converted to the JDBC URL by the backend start
command. Render supplies `PORT`; the backend uses it automatically.

The exact service commands are:

```text
Backend build:  ./mvnw clean package -DskipTests
Backend start:  sh -c 'java -jar target/colonyconnect-0.0.1-SNAPSHOT.jar --spring.datasource.url=jdbc:${DB_URL}'
Frontend build: npm ci && npm run build
Frontend publish directory: dist
```

## API overview

The backend exposes REST resources under:

`/auth`, `/users`, `/communities`, `/buildings`, `/residents`,
`/complaints`, `/announcements`, `/visitors`, `/maintenance-requests`, and
`/dashboard`.

Login returns a JWT. Send it on protected requests with:

```text
Authorization: Bearer <token>
```

## Security notes

- Never commit real database passwords, JWT secrets, or `.env` files.
- Use a long random `JWT_SECRET` outside local development.
- The default JWT value is only a development fallback and must be replaced.
- `spring.jpa.hibernate.ddl-auto=update` is convenient for local development;
  use a managed migration strategy before production deployment.

## Project status

The current MVP includes the backend modules and React interface listed above.
Deployment, CI/CD, real-time notifications, and production infrastructure are
outside the current repository scope.
