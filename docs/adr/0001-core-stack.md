# ADR-001: Core stack for Launchpad

- Status: Accepted
- Date: 2026-11-17

## Context

Launchpad is a resume-showcase project: it has to demonstrate the stack
employers actually hire for, and it has to be a stack I can explain in
interviews. My resume already claimed Java / Spring Boot / PostgreSQL /
React, but no project backed those claims up.

## Decision

- Frontend: React + TypeScript, built with Vite
- Backend: Java 21 + Spring Boot (Maven)
- Database: PostgreSQL 17, run locally via Docker Compose
- One monorepo: `web/` for the frontend, `api/` for the backend
- GitHub Actions CI on every pull request

## Consequences

- The resume claims are now backed by a real, working project.
- Spring Boot is slower to start with than Node/Express, but it matches
  the enterprise roles I am applying to.
- Deliberately not used (yet): Redis, microservices, GraphQL, Next.js —
  none of them solve a problem this app actually has.