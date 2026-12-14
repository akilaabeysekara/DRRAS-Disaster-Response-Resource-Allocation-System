# DRRAS 1.0

Disaster Response and Resource Allocation System. Officers and administrators record disasters, victims, shelters, inventory, rescue, and aid. The system recommends priorities and allocations. A person confirms every operational change.

This repository is the completed 1.0 deliverable. It contains the Spring Boot API and the React application.

## Architecture

The API is a layered monolith: controller, service, repository. Spring Boot 3.3.5 runs on Java 21. MySQL 8 holds the data. Flyway owns the schema and Hibernate validates it. Authentication is a Bearer JWT. Roles are `ADMIN`, `OFFICER`, and `PUBLIC`.

The frontend is a Vite, React, and TypeScript application. In development it proxies `/api` to the API. A production build calls the API origin set in `VITE_API_BASE_URL`. Password recovery is a public forgot-password page and a reset page. The API emails a time-limited link through SMTP. Brevo, or another relay, is selected with environment variables.

Decision support reads recorded data and does not register victims, reserve stock, allocate resources, approve aid, or start a rescue. Geographical screens use stored coordinates. Weather on the map and in risk notes comes from stored observations.

Production runs in Docker Compose as MySQL, a one-shot migration command, and the API. An optional TLS proxy is used only when the operator supplies certificates. The production database volume is `drras_mysql_data`. It is not the development database `drras_db`.

## Where to read more

| Topic | Document |
|---|---|
| Backend setup, API, schema, tests, development environment | [DRRAS-Back-End/docs/BACKEND.md](DRRAS-Back-End/docs/BACKEND.md) |
| Frontend setup and screens | [DRRAS-Front-End-React/README.md](DRRAS-Front-End-React/README.md) |
| Production deployment, production environment, backup and recovery | [DRRAS-Back-End/docs/PRODUCTION.md](DRRAS-Back-End/docs/PRODUCTION.md) |
| Historical backend checklist | [DRRAS-Back-End/docs/DEVELOPMENT_CHECKLIST.md](DRRAS-Back-End/docs/DEVELOPMENT_CHECKLIST.md) |

## Current local deployment

On this machine the API is http://127.0.0.1:8080 and the frontend is http://127.0.0.1:4173. Sign-in details are in the gitignored file `DRRAS-Back-End/.env.accounts`. Secrets are not in Git. HTTPS is not configured because `deploy/certs/` has no certificate files.
