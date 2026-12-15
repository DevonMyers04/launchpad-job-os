# Launchpad

Job search command center for early-career software engineers — track applications, assessments, referrals, and prep in one place instead of a spreadsheet that goes stale.

Built for my own search: I am applying to new-grad software engineering roles, and I wanted a tool that treats an application as a pipeline with stages and follow-ups, not a row in a sheet.

## Status

In progress. The backend is built and tested; the frontend is underway.

**Built so far**

- **Authentication, end to end** — register, login, logout, and current-user endpoints. Passwords are hashed with BCrypt; sessions use a signed JWT in an HttpOnly, SameSite=Lax cookie (24-hour expiry). A Spring Security filter chain leaves only register, login, and health public.
- **Owner-scoped application tracking** — full CRUD for a user's own applications, with status, process-type, and text filters, server-side pagination, and a derived 45-day "ghosted" flag for applications that have gone silent. Another user's records return 404, so their existence is never revealed.
- **Database** — PostgreSQL via Docker Compose, schema managed with Flyway migrations.
- **Tests and CI** — 14 automated tests (JUnit + Testcontainers against a real PostgreSQL) covering the auth and application flows, including negative cases: duplicate registration, wrong password, unauthenticated access, and cross-user isolation. GitHub Actions runs them on every pull request.

**In progress / next**

- React + TypeScript frontend: forms wired to the API, then a dashboard view of the pipeline.
- Deployment with a live URL.

## Stack

- **Backend:** Java, Spring Boot (Web, Data JPA, Security), Flyway
- **Frontend:** React, TypeScript
- **Database:** PostgreSQL (Docker Compose)
- **Testing / tooling:** JUnit, Testcontainers, GitHub Actions, Docker

## Structure

- `api/` — Spring Boot backend
- `web/` — React frontend
- `docs/` — architecture decisions and notes
