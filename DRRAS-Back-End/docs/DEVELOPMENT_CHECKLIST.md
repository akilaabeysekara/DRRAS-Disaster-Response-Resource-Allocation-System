# DRRAS Backend — Development Checklist

DRRAS 1.0 is the final deliverable. This file is the historical record of the backend work. An unchecked item was not accepted into that release. It is not a remaining task.

Legend: `[x]` done and verified · `[ ]` pending · `[~]` partially done

## Agreed decisions

| Decision | Choice |
|---|---|
| Role model | Move to proposal roles: `ADMIN`, `OFFICER`, `PUBLIC` |
| Schema management | Flyway owns the schema (V1 baseline + versioned migrations); Hibernate `ddl-auto=validate` |
| Phase 1 gaps | Fixed per module, before that module's Phase 3 work (no full-codebase refactor) |
| Database tests | Testcontainers MySQL, test scope only |
| Disaster event state | `status` is the single source of truth; `active` is derived from it and never stored. `active` stays in responses and is accepted as a deprecated request alias only when `status` is absent (conflicting values → 400). Legacy mapping — create: `true`→ACTIVE, `false`→RESOLVED; update: ACTIVE/CONTAINED+`false`→RESOLVED, UNVERIFIED+`true`→ACTIVE, UNVERIFIED+`false`→DISMISSED, RESOLVED+`true`→ACTIVE (reopen, clears `endTime`), DISMISSED+`true`→409. Keep the alias until existing consumers have migrated |
| New scoring inputs | `severity`, `affectedPopulation`, `vulnerabilityLevel`: optional during the compatibility period (documented as required for updated clients). Missing inputs → zone risk `UNASSESSED`, never a default. Omitted on update → existing value kept. Invalid supplied values → 400. Backfill only from existing data |
| Zone risk score | Computed on read from current inputs (not stored); reuses `SeverityScoringService` disaster-type weights |
| First task | Global exception handling, then security lockdown |
| Authorization style | Central URL rules in `SecurityConfig`, `denyAll()` fallback; method security for fine-grained checks |
| CORS | Per-profile origins, no credentials (Bearer tokens) |
| Secrets | Environment variables (local: gitignored `.env`) |
| Dev database | Disposable. Recreated with `scripts/setup-dev-db.sh`; app connects as `drras_app` (privileges on `drras_db` only) |
| Dev accounts | Seeded by `DevDataSeeder` (dev profile only), passwords from `.env` |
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
- [x] **Clean development database** (Nov 23, 2026)
  - `drras_db` dropped and recreated (utf8mb4); 37 other MySQL databases verified unchanged
  - Dedicated MySQL user `drras_app` with privileges on `drras_db` only; the app no longer uses root
  - Schema (22 tables) created by Hibernate from the entities; verified with `ddl-auto=validate`
  - `scripts/setup-dev-db.sh` makes the reset repeatable and writes a fresh `.env` (secrets never printed)
  - `DevDataSeeder` creates `admin@`, `officer@`, `public@drras.dev` in the dev profile
  - Fixed `IdGenerator`: 12 services used wrong (plural) table names; the swallowed SQL error made every new record reuse `XXX001` and overwrite the previous one. Errors now propagate.
  - Tests: `IdGeneratorTest`, `DevDataSeederTest`
- [ ] Rotate the MySQL **root** password (it is in Git history and shared with other local projects; the app no longer uses it)
- [ ] Remove `util/PasswordTest` from main sources
- [~] Logging conventions — `show-sql` now dev profile only (Phase 3 step 1)
- [ ] Pagination for list endpoints

## Phase 2 — Authentication and security

- [x] **Security lockdown** (Nov 23, 2026) — verified live on the clean database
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
  - [x] Old roles removed; role migration not needed (database recreated instead)
- [ ] Production bootstrap for the first ADMIN account (prod profile has no seeder)
- [ ] Victim requests: `status`/`priorityLevel` should be server-assigned (anonymous reporters can currently set `status`)
- [ ] Public victim-request summary endpoint without personal data (future)
- [ ] Server-side token revocation (`tokenVersion` on logout / password change)
- [ ] Rate limiting for login, register, and anonymous victim requests
- [ ] Fix `UserServiceImpl.updateUser` duplicate-check null guards; separate create/update DTOs
- [ ] Prevent deleting/demoting the last ADMIN
- [ ] Ownership checks (PUBLIC users see only their own donations) — needs user↔donor link (Phase 4)

## Phase 3 — Core business modules

- [x] **Step 1 — Flyway baseline** (Nov 23, 2026)
  - `flyway-core` + `flyway-mysql` (versions managed by Spring Boot, Flyway 10.10)
  - `V1__baseline_schema.sql`: the Hibernate-generated 22-table schema (from `mysqldump --no-data`), tables ordered by foreign-key dependency
  - `ddl-auto=validate`, `generate-ddl` removed, `baseline-on-migrate=false` (verified: the app refuses to start on an unmanaged non-empty schema)
  - Verified: `drras_db` reset, Flyway applied V1, Hibernate validation passed, schema metadata (columns, indexes, FKs, checks, table options — 250 rows) identical to the Hibernate schema; restart reports "up to date"; seeder, login and inserts work
  - Rule: never edit an applied migration; every schema change is a new `V<n>__*.sql`
- [x] **Step 2 — Testcontainers MySQL scaffold** (Nov 23, 2026)
  - Test scope only: `spring-boot-testcontainers`, `testcontainers-junit-jupiter`, `testcontainers-mysql`, all 1.21.4. Failsafe runs `*IT` on `mvn verify`; `mvn test` stays at the unit and slice tests
  - Docker Engine 29.9.3 here accepts API 1.40–1.56. Spring Boot's Testcontainers 1.19.8 sends API 1.32 and was rejected locally. 1.21.4 negotiates 1.44 (2.x not used: it renames the artifacts)
  - `MySqlIntegrationTest` shares one `mysql:8.0` container (database `test`). `FlywayMigrationIT`: Flyway applied V1 to schema `test`, Hibernate `validate` passed, 22 tables, no dev seed data. `drras_db` was not touched
  - The Docker CLI context `desktop-linux` points at a missing Desktop socket. Testcontainers uses `/var/run/docker.sock` directly, so tests passed without changing that context
- [ ] Step 3 — Safe ID generation (`id_sequence` table, atomic upsert; keep 4-digit RST/RMS format)
- [ ] Add `@Transactional` boundaries in the services touched by Phase 3
- [x] **Disaster management** (Nov 26, 2026)
  - Status is stored (`UNVERIFIED`, `ACTIVE`, `CONTAINED`, `RESOLVED`, `DISMISSED`). `active` is derived in responses and accepted on input only when `status` is absent
  - Optional severity. Zone population and vulnerability stay empty until supplied, and missing inputs leave risk `UNASSESSED`
  - V7 backfills status from the existing active flag and does not invent severity or population. Tests apply V7; `drras_db` was not migrated
  - External disaster data hooks remain Phase 5
- [x] **Zone risk assessment** (Nov 26, 2026)
  - Score is computed on read from severity, the existing disaster-type weight, population, and vulnerability
- [ ] Rescue team management (availability status)
- [x] **Shelter management** (Nov 26, 2026)
  - Registration, status (`OPEN` / `SUSPENDED` / `CLOSED`), server-owned occupancy, and availability by district, province, and free space
  - Check-in, check-out, and transfer with one active stay per victim request; victim-request status is unchanged
  - Locks: shelters by UUID, then the victim request, then the stay. A stale check-out or transfer returns 409 and does not change occupancy
  - V6 preflight refuses occupancy that does not match resident rows, negative counts, or residents above capacity. It does not rewrite those numbers. Tests apply V6; `drras_db` was not migrated
  - Staff user id is stored on shelter and stay events. Public shelter history omits the actor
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

## Progressive registration and aid handover

Staff `POST /api/v1/victim-requests/emergency` may omit name, phone, and a victim pin. `locationAccuracy` is `EXACT`, `APPROXIMATE`, `UNKNOWN`, or `DISASTER_AREA`. Unknown and disaster-area requests store no victim coordinates. Public `POST /api/v1/victim-requests` still requires a name, phone, and an exact location that is not the disaster's own pin. The request UUID is the registration reference.

People (`/api/v1/people`) have no login. Households are `FAMILY` or `SINGLE_PERSON`. A person has at most one open membership; closing it keeps the row. Identity verification and household composition verification are separate and do not cascade. Residency is stored per person and disaster and does not block aid.

Aid confirm accepts a body with `acknowledgement` and per-reservation `deliveredQuantity`. Omitted lines deliver the full reservation. A remainder can be `RETURN_TO_STOCK` or `WRITE_OFF`, or the line can set `returnedQuantity` and `writtenOffQuantity` together. Delivered, returned, and written-off quantities must add up to the reserved quantity. Package contents stay unchanged. Allocation, dispatch, delivery, cancellation, and confirmation record the signed-in officer. Existing events keep a null actor. `GET /api/v1/aid-distributions/{id}` stays staff-only; a QR code carries that id and is not a credential. `GET /api/v1/people/possible-matches` returns hints. Linking is an explicit `POST /api/v1/victim-requests/{id}/link-person`. Residency stays one row per person and disaster. Each change is appended to `GET /api/v1/people/{id}/residencies/history` with the officer and the previous and new classification. `GET /api/v1/reports/disasters/{id}` keeps declared headcount and registered people separate.

## Phase 7 — Quality and deployment

- [ ] Integration tests (Testcontainers MySQL)
- [ ] Security and error-handling verification
- [ ] Docker and deployment documentation

## Geographical backend — audit accepted

Accepted on 1 Dec 2026. The six geographical requirements are already implemented. Do not add another geographical implementation, schema change, mapping dependency, or further geographical-backend change.

Delivered on `b263199` and `36dee18`, still present on `main` after `085d707`:

- [x] Victim GPS registration, including `DEVICE_GPS` and `MANUAL_MAP`, with latitude and longitude validated as a pair
- [x] Emergency registration may omit a victim pin (`UNKNOWN` or `DISASTER_AREA`)
- [x] Staff-only victim map at `GET /api/v1/geo-map/victims` (no name or phone on markers)
- [x] Disaster zones with an optional GeoJSON polygon and a label pin
- [x] Calculated zone risk kept separate from a manual override
- [x] Nearby shelters and located inventory by radius, without automatic allocation

Staff map and inventory-nearby routes stay ADMIN/OFFICER only. Public reads do not return victim coordinates or zone polygons. The React application reads the staff map. Decision support is read-only and is part of the 1.0 release.
