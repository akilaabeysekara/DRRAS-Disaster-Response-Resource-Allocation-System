# DRRAS backend

Spring Boot 3.3.5, Java 21, MySQL 8, Flyway, and Spring Security. The default profile is `dev`. Production deployment, production variables, and backup are in [PRODUCTION.md](PRODUCTION.md).

## Local setup

From `DRRAS-Back-End`:

```bash
./scripts/setup-dev-db.sh
./mvnw spring-boot:run
```

`scripts/setup-dev-db.sh` drops and recreates only `drras_db`, creates the `drras_app` account, and writes a gitignored `.env`. It asks for confirmation. Do not run it against the Compose production database.

The dev profile seeds `admin@drras.dev`, `officer@drras.dev`, and `public@drras.dev` when `DEV_ADMIN_PASSWORD`, `DEV_OFFICER_PASSWORD`, and `DEV_PUBLIC_PASSWORD` are set. Those accounts are not production accounts.

Copy `.env.example` when you need to fill values by hand. `.env` stays gitignored.

## Environment variables

Development reads a gitignored `.env` from the backend module. Cursor and Maven start in that directory. IntelliJ's default working directory is the parent project, so startup also reads `DRRAS-Back-End/.env` and the `.env` next to `target/classes`. An operating-system variable wins over the file. Docker injects the variables and does not ship `.env`.

| Variable | Use |
|---|---|
| `DB_URL` | JDBC URL. Development default is local `drras_db`. |
| `DB_USERNAME` | Database user. Development uses `drras_app`. |
| `DB_PASSWORD` | Database password. |
| `JWT_SECRET` | At least 32 bytes. Changing it signs everyone out. |
| `JWT_EXPIRATION_MS` | Token lifetime. Default 86400000. |
| `HF_TOKEN` | Optional model narrator. Empty means the assistant returns the recorded answer only. |
| `OPENWEATHER_API_KEY` | Optional OpenWeather key. The dashboard records a current-location observation when it is set. |
| `DEV_ADMIN_PASSWORD`, `DEV_OFFICER_PASSWORD`, `DEV_PUBLIC_PASSWORD` | Dev-profile seed passwords. 12 to 100 characters with a letter and a digit. |
| `CORS_ALLOWED_ORIGINS` | Required on the `prod` profile. Explicit `http` or `https` origins, comma-separated. No wildcard. |

Production Compose uses `DRRAS_MYSQL_PASSWORD`, `DRRAS_MYSQL_ROOT_PASSWORD`, `DRRAS_MYSQL_MIGRATOR_PASSWORD`, `DRRAS_JWT_SECRET`, and `DRRAS_CORS_ALLOWED_ORIGINS` in gitignored `.env.prod`. Those names are separate from the development `.env` so Compose cannot attach to `drras_db`. The first administrator variables and the migration flag are documented in [PRODUCTION.md](PRODUCTION.md).

## Database schema and migrations

Flyway applies `src/main/resources/db/migration`. Hibernate uses `ddl-auto=validate` and does not change the schema. Application startup does not migrate. An applied file is never edited. The next change is a new `V<n>__*.sql`.

| Version | File | What it adds |
|---|---|---|
| 1 | `V1__baseline_schema.sql` | Baseline tables |
| 2 | `V2__uuid_primary_keys.sql` | UUID primary keys |
| 3 | `V3__resource_stock_movements.sql` | Stock movements |
| 4 | `V4__rescue_mission_assignments.sql` | Rescue assignment records |
| 5 | `V5__donation_and_distribution_workflow.sql` | Donation and aid workflow |
| 6 | `V6__shelter_occupancy_workflow.sql` | Shelter occupancy |
| 7 | `V7__disaster_status_and_zone_risk.sql` | Disaster status and zone risk history |
| 8 | `V8__progressive_registration_and_aid_handover.sql` | People, households, and aid handover |
| 9 | `V9__geographical_locations.sql` | Location history and map fields |
| 10 | `V10__stock_accountability.sql` | Stock actors and reconciliation |
| 11 | `V11__user_token_version.sql` | Token version used by logout and password change |

`DrrasSchemaMigrate` is the production migration command. `DrrasDatabaseMigrate` only rehearses the historical V2 migration on local `drras_db`.

On a new Compose volume, `docker/mysql/init/01-privileges.sh` runs during MySQL's first start. That temporary server has no TCP port, so the script connects through `/var/run/mysqld/mysqld.sock`. It leaves `drras_migrator` able to change the schema and `drras_app` able to `SELECT`, `INSERT`, `UPDATE`, and `DELETE`.

## API

Successful JSON responses use `status`, `message`, and `data`. List endpoints return the full list when `page` and `size` are omitted, and a page when both are present. Delete is limited to `ADMIN`.

| Caller | Access |
|---|---|
| Anonymous | `POST /api/v1/auth/login`, `POST /api/v1/auth/register`, `POST /api/v1/victim-requests`, `POST /api/v1/weather-data/current`, and GET on alerts, disaster events, disaster zones, shelters, damage reports, donations, and weather. Health probes are also public. |
| Signed-in user | Logout, create a donor or donation, and `POST /api/v1/ai/chat`, `POST /api/v1/chat/message`, `POST /api/v1/decision-support/assist`. |
| `ADMIN` or `OFFICER` | Operational reads and writes, including `/api/v1/geo-map/**` and the decision-support reads. |
| `ADMIN` | `/api/v1/users/**`, every `DELETE`, and donation-payment writes. |
| Anyone else | Denied. |

Public reads omit personal data. Victim map markers do not include a name or phone number. Zone polygons are not on public reads.

The main resources are:

- `/api/v1/auth` — login, register, logout
- `/api/v1/users` — administrator account management
- `/api/v1/disaster-events` and `/api/v1/disaster-zones` — disasters, affected areas, calculated risk, and manual risk override
- `/api/v1/victim-requests` — public registration, staff emergency registration, status changes, and linked people
- `/api/v1/people`, `/api/v1/households` — people without logins, and households
- `/api/v1/geo-locations` and `/api/v1/geo-map` — stored places and staff map layers for victims, zones, disasters, shelters, inventory, weather, and locations
- `/api/v1/shelters` and `/api/v1/shelter-residents` — shelter registration, check-in, check-out, and transfer
- `/api/v1/rescue-teams`, `/api/v1/rescue-missions`, `/api/v1/rescue-updates`
- `/api/v1/resources` and `/api/v1/inventory` — catalogue, stock, receipts, reservations, allocation, transfer, and adjustment
- `/api/v1/donors`, `/api/v1/donations`, `/api/v1/donation-items`, `/api/v1/donation-payments`
- `/api/v1/aid-packages`, `/api/v1/aid-package-items`, `/api/v1/aid-distributions` — create, dispatch, deliver, confirm, and cancel
- `/api/v1/alerts`, `/api/v1/damage-reports`, `/api/v1/weather-data`, `/api/v1/reports/disasters/{id}`
- `/api/v1/decision-support/risks`, `/priorities`, `/shortages`, `/allocations`, and `/assist` — advisory only
- `/api/v1/chat/message` and `/api/v1/ai/chat` — the same advisory answer; a configured model may narrate it and cannot perform an operation

Anonymous login is limited to 10 requests a minute, registration to 5, anonymous victim requests to 10, and current-weather recording to 6. The limiter uses the connection address. Current weather stays limited for signed-in callers because each call can reach OpenWeather.

## Testing

From `DRRAS-Back-End`, with Java 21:

```bash
./mvnw test
./mvnw verify
```

`./mvnw test` runs the unit and slice tests. `./mvnw verify` also runs the `*IT` classes against one Testcontainers MySQL 8 database. Docker must be available for the integration tests. Those tests do not use `drras_db` or the Compose volume.

The unit tests cover services, security rules, JWT, password policy, exceptions, decision support, and geography. The integration tests cover Flyway, startup refusal when migration history has failed, victim registration, shelter occupancy, inventory, rescue, and donation aid.

Frontend tests are documented in the frontend README.
