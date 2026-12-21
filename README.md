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
| PayHere sandbox card checkout | [DRRAS-Back-End/docs/PAYHERE.md](DRRAS-Back-End/docs/PAYHERE.md) |
| Historical backend checklist | [DRRAS-Back-End/docs/DEVELOPMENT_CHECKLIST.md](DRRAS-Back-End/docs/DEVELOPMENT_CHECKLIST.md) |

## Current local deployment

The Docker stack is running on this machine. The API is http://127.0.0.1:8080 and the frontend is http://127.0.0.1:4173. `.env.prod` allows `https://akilaabeysekara.com`, `https://drras-frontend.vercel.app`, and the local preview origins `http://127.0.0.1:4173` and `http://localhost:4173`. The local frontend calls the local API. A Vercel build still needs `VITE_API_BASE_URL` set to the public API origin. MySQL data is the named volume `drras_mysql_data`. Flyway versions 1 through 15 are applied. The realistic seed is loaded, and the production administrator was created and then the four bootstrap variables were removed from `.env.prod`. Sign-in details for the demonstration officer and public accounts are in `DRRAS-Back-End/scripts/seed-realistic-data.sql`. Secrets are not in Git. The host MySQL service is separate and was not changed.

HTTPS is not configured on this machine because `deploy/certs/` has no certificate files. Public hosting is not finished. PayHere sandbox stays on, and live payments stay off.

## Remaining actions before the public site

PayHere approved `https://akilaabeysekara.com` and rejected `drras.akilaabeysekara.com`. The production origin in `.env.prod` is therefore the apex host. `www.akilaabeysekara.com` currently points at the existing portfolio and should be left as it is. The apex record currently points at Namecheap parking, and `drras.akilaabeysekara.com` has no DNS record.

1. Create a DigitalOcean droplet and provide SSH access. This machine has no DigitalOcean login.
2. Point the Namecheap A record for `akilaabeysekara.com` at that droplet. Leave `www` and `mail.drras` unchanged.
3. On the droplet, start the Compose stack with `.env.prod` and issue TLS certificates into `deploy/certs/`.
4. Complete one PayHere sandbox card payment on the public HTTPS site, including the notification and the Brevo receipt.
5. Live PayHere stays off until that sandbox payment succeeds and you explicitly approve live mode.
