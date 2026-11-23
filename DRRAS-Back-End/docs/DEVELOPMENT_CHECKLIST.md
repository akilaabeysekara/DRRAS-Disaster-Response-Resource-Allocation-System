# DRRAS Backend — Development Checklist

Legend: `[x]` done and verified · `[ ]` pending · `[~]` partially done

## Agreed decisions

| Decision | Choice |
|---|---|
| Role model | Move to proposal roles: `ADMIN`, `OFFICER`, `PUBLIC` |
| Schema management | Introduce Flyway before Phase 3 schema changes (replaces `ddl-auto=update`) |
| First task | Global exception handling, then security lockdown |
| Authorization style | Central URL rules in `SecurityConfig`, `denyAll()` fallback; method security for fine-grained checks |
| CORS | Per-profile origins, no credentials (Bearer tokens) |
| Secrets | Environment variables (local: gitignored `.env`) |
| Architecture | Layered modular monolith (controller → service → repository) |

## Phase 0 — Audit findings (Nov 2026)

Stack: Spring Boot 3.3.5, Java 21, MySQL, JPA, Spring Security + JJWT 0.11.5, ModelMapper, Lombok.

Existing: 22 entities with CRUD controllers/services, JWT login, BCrypt, severity scoring for victim requests, AI chat via Hugging Face.

Known problems (tracked below):
- Public endpoints use `/**` with `permitAll()` for all HTTP methods (anyone can modify/delete).
- `@PreAuthorize` on `UserController` is ineffective (no `@EnableMethodSecurity`).
- No CORS configuration in Spring Security.
- Expired/invalid JWT throws inside `JwtAuthFilter`.
- DB password and JWT secret committed in `application.properties` (also in Git history).
- No `@Transactional` in any service.
- Race-prone ID generation (`IdGenerator`, and `findAll()`-based generation in 4 services).
- Inconsistent controller responses (4 controllers return raw strings / `ResponseEntity<?>`).
- No public registration endpoint.
- No risk score on disasters/zones, no team availability, no allocation entity, no payment status/gateway.
- AI chat calls the backend over HTTP and sends full datasets (incl. contact numbers) to a third-party model.
- `ddl-auto=update` with schema drift (stale `recipient` table fails to alter on startup).

## Phase 1 — Backend foundation

- [x] **Global exception handling** (Nov 23, 2026)
  - `ApiException` base type carrying an HTTP status; `CustomException` (400), `ResourceNotFoundException` (404)
  - Removed `RuntimeException → 401` mapping; added handlers for malformed JSON, type mismatch, missing params, 405, 415, unknown endpoint 404, DB integrity 409, `AuthenticationException` 401, `AccessDeniedException` 403
  - Unexpected errors are logged and return a generic 500
  - Login throws `BadCredentialsException` (still 401, same message)
  - Rescue team / mission / update and weather services throw `ResourceNotFoundException`
  - Tests: `GlobalExceptionHandlerTest`, `AuthServiceImplTest`, `NotFoundExceptionServiceTest` (23 passing)
- [ ] Migrate remaining "not found" `CustomException` usages (18 services) to `ResourceNotFoundException` — do per module in Phase 3
- [ ] Unify all controllers on `APIResponse` (RescueTeam, RescueMission, RescueUpdate, WeatherData, AI chat)
- [x] Externalize secrets (env vars / gitignored `.env`) + Spring profiles (`dev` default, `prod`) — done in Phase 2 security task
- [ ] Rotate the MySQL password (manual, see Phase 2 notes)
- [ ] Remove `util/PasswordTest` from main sources
- [ ] Logging conventions
- [ ] Pagination for list endpoints

## Phase 2 — Authentication and security

- [~] **Security lockdown** (Nov 23, 2026) — code done and tested; DB role migration pending
  - [x] `@EnableMethodSecurity`; `UserController` uses `hasRole('ADMIN')`
  - [x] URL access matrix in `SecurityConfig` with `denyAll()` fallback (anonymous / PUBLIC / OFFICER / ADMIN)
  - [x] Victim requests: anonymous `POST` only; reading is ADMIN/OFFICER
  - [x] Global CORS (`CorsConfig`), origins per profile; dev = `http://localhost:5173`; credentials disabled; controller `@CrossOrigin` removed
  - [x] `JwtAuthFilter`: invalid/expired/forged tokens and disabled/deleted users are treated as anonymous
  - [x] Roles `ADMIN` / `OFFICER` / `PUBLIC` (`ROLE_` authorities); role column mapped as `VARCHAR(20)`
  - [x] Login rejects disabled accounts (after password check)
  - [x] `POST /api/v1/auth/register` (always `PUBLIC`)
  - [x] JWT secret rotated; DB/JWT secrets from env vars; `.env.example`; `.env` gitignored
  - [x] Tests: `SecurityConfigTest` (500 cases incl. 488-case access matrix), `JwtUtilTest`, `CustomUserDetailsServiceTest`, `AuthServiceImplTest`
  - [ ] Run `docs/db/001-role-migration.sql` (awaiting approval; until then non-ADMIN users cannot log in and `GET /users` fails)
  - [ ] Rotate MySQL password and update `.env`
- [ ] Public victim-request summary endpoint without personal data (future)
- [ ] Server-side token revocation (`tokenVersion` on logout / password change)
- [ ] Rate limiting for login, register, and anonymous victim requests
- [ ] Fix `UserServiceImpl.updateUser` duplicate-check null guards; separate create/update DTOs
- [ ] Prevent deleting/demoting the last ADMIN
- [ ] Ownership checks (PUBLIC users see only their own donations) — needs user↔donor link (Phase 4)

## Phase 3 — Core business modules

- [ ] Introduce Flyway baseline migration
- [ ] Add `@Transactional` boundaries in services
- [ ] Replace ID generation strategy
- [ ] Disaster management (status, severity, external data hooks)
- [ ] Risk assessment engine (documented formula, unit-tested)
- [ ] Rescue team management (availability status)
- [ ] Shelter management (capacity rules)
- [ ] Medical resource management
- [ ] Resource allocation records

## Phase 4 — Advanced business features

- [ ] Intelligent allocation algorithm (explainable, no double allocation)
- [ ] Disaster-zone prioritization
- [ ] Deployment tracking
- [ ] Donation campaigns and payment status
- [ ] Payment gateway (PayHere/Genie) with webhook verification

## Phase 5 — Advanced architecture

- [ ] Kafka events
- [ ] WebSocket notifications
- [ ] External disaster/weather APIs
- [ ] AI chatbot redesign (service calls instead of HTTP self-calls, PII minimization, incident creation with validation)

## Phase 6 — Analytics and integration

- [ ] Analytics/dashboard endpoints
- [ ] OpenAPI documentation
- [ ] Frontend integration

## Phase 7 — Quality and deployment

- [ ] Integration tests (Testcontainers MySQL)
- [ ] Security and error-handling verification
- [ ] Docker and deployment documentation
