# Athena — Learning Management System

A personal full-stack LMS to organize study material (markdown / HTML), read it,
and self-test with quizzes you author and import as JSON.

**Stack:** Spring Boot 4 (Java 21) · Spring Data JPA · React (Vite) · H2 (local) /
PostgreSQL (cloud).

## Project layout
```
athena/
├── backend/    Spring Boot REST API (Maven)
├── frontend/   React single-page app (Vite)
└── docs/       requirements, data model, decisions
```

## Running locally

**Backend** (http://localhost:8080):
```bash
cd backend
./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
```
Uses the `local` profile + an embedded H2 database (file: `backend/data/athena`).
Browse the DB at http://localhost:8080/h2-console.

**Frontend** (http://localhost:5173):
```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173 — it should show "Connected" if the backend is running.

## Environments
- **local** — H2, no install needed (default profile).
- **prod** — PostgreSQL on AWS RDS; DB credentials come from environment
  variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`). Run with
  `--spring.profiles.active=prod`.
