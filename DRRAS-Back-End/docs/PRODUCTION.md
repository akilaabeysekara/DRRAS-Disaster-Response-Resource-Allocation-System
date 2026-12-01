# DRRAS production deployment

This deployment runs the API and a new MySQL 8.0 database in Docker Compose. The database data is stored in the named volume `drras_mysql_data`. That volume is not the host MySQL server and it is not `drras_db`.

The development database `drras_db` stays where `scripts/setup-dev-db.sh` created it. Do not point this stack at it, do not publish container port 3306, and do not run `scripts/setup-dev-db.sh` or `lk.ijse.drras.db.DrrasDatabaseMigrate` as part of deployment. `DrrasDatabaseMigrate` is the local V2 rehearsal tool. It is locked to `drras_db` on `127.0.0.1` and to a fixed local backup. The production command is `lk.ijse.drras.db.DrrasSchemaMigrate`.

The container image runs as the non-root user `drras` and defaults to the `prod` profile. It does not contain `.env` or any secret.

## Environment configuration

Create a gitignored `.env.prod` next to `docker-compose.yml`. Docker Compose must be started with `--env-file .env.prod` so the development `.env` is not used for interpolation.

```properties
DRRAS_MYSQL_PASSWORD=replace-with-a-long-random-password
DRRAS_MYSQL_ROOT_PASSWORD=replace-with-a-different-long-random-password
DRRAS_JWT_SECRET=replace-with-at-least-32-bytes-of-random-data
DRRAS_CORS_ALLOWED_ORIGINS=https://your-frontend.example.com
DRRAS_JWT_EXPIRATION_MS=86400000
DRRAS_HF_TOKEN=

DRRAS_ADMIN_BOOTSTRAP_USERNAME=prod_admin
DRRAS_ADMIN_BOOTSTRAP_EMAIL=admin@your-domain.example
DRRAS_ADMIN_BOOTSTRAP_PHONE=0712345678
DRRAS_ADMIN_BOOTSTRAP_PASSWORD=replace-with-at-least-12-characters
```

`DRRAS_JWT_SECRET` can be generated with `openssl rand -base64 64`. Changing it invalidates every issued token.

The Compose file maps those values into the application environment:

| Application variable | Purpose |
|---|---|
| `SPRING_PROFILES_ACTIVE=prod` | Requires `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, and `CORS_ALLOWED_ORIGINS`. There is no localhost or root fallback. |
| `DB_URL` | `jdbc:mysql://mysql:3306/drras?createDatabaseIfNotExist=false` inside the Compose network. |
| `DB_USERNAME` / `DB_PASSWORD` | The Compose database user `drras_app`. |
| `CORS_ALLOWED_ORIGINS` | Comma-separated frontend origins. Credentials stay disabled. |
| `ADMIN_BOOTSTRAP_*` | First administrator only. See below. |
| `DRRAS_APPLY_MIGRATIONS` | Set to `true` only on the one-shot migrate service. The application ignores it. |

The production profile logs at INFO. SQL statements, bind values, and security debug logs are off. Actuator exposes health only. Stack traces are not included in error responses.

Local development is unchanged: the default profile is still `dev`, with the local datasource fallback and `http://localhost:5173`.

## Start the stack

From `DRRAS-Back-End`:

```bash
docker compose --env-file .env.prod up -d --build
```

Startup order:

1. MySQL 8.0 becomes healthy. Its data directory is the named volume `drras_mysql_data`. No host port is published.
2. The `migrate` service runs `DrrasSchemaMigrate` with `DRRAS_APPLY_MIGRATIONS=true`.
3. The application starts only after that command exits successfully. Its readiness check calls `GET /actuator/health/readiness`.

The application listens on host port 8080.

Confirm the volume is a Docker volume and not a host MySQL directory:

```bash
docker volume inspect drras_mysql_data
```

## Migrations

Application startup does not apply migrations. `GuardedFlywayMigrationStrategy` validates the schema and refuses to start when a migration is pending or failed. Hibernate then validates the entities. Do not turn on automatic Flyway migration.

`DrrasSchemaMigrate` is the production command. It reads `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`, and it applies pending files under `classpath:db/migration` only when `DRRAS_APPLY_MIGRATIONS` is exactly `true`. It refuses a failed Flyway history, refuses `createDatabaseIfNotExist=true`, and refuses every loopback host (`localhost`, `127.0.0.1`, `::1`, and `0.0.0.0`). It does not call `clean` or `repair`, and it does not call `DrrasDatabaseMigrate`.

The migrate service is that command:

```bash
docker compose --env-file .env.prod run --rm migrate
```

A current schema prints `SCHEMA_CURRENT=true` and leaves the data in place. Pending work prints `SCHEMA_MIGRATED=` and the applied versions. The database URL and password are not printed.

If Flyway history contains a failed migration, restore a backup. Do not repair or retry from the application.

## Backup and restore

Back up the Compose database `drras`. This does not read or write host `drras_db`.

```bash
docker compose --env-file .env.prod exec -T mysql \
  sh -c 'mysqldump -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" --single-transaction --routines "$MYSQL_DATABASE"' \
  > drras-backup.sql
```

Restore that file into the same Compose database:

```bash
docker compose --env-file .env.prod exec -T mysql \
  sh -c 'mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE"' \
  < drras-backup.sql
```

Do not import `drras-backup.sql` with a host `mysql` client pointed at `drras_db`. Take a fresh backup before running the migrate service against a database that already contains data.

## Administrator initialization

Registration cannot create an `ADMIN` account. On the `prod` profile, `ProdAdminBootstrap` runs after the schema is valid:

- If any `ADMIN` already exists, it does nothing. A leftover bootstrap password does not reset that account.
- If none exists, `ADMIN_BOOTSTRAP_USERNAME`, `ADMIN_BOOTSTRAP_EMAIL`, `ADMIN_BOOTSTRAP_PHONE`, and `ADMIN_BOOTSTRAP_PASSWORD` are required. The password must be 12 to 100 characters. The username, email, and phone use the same shape as a normal user. The account is created through `UserService.createUser`, which stores a BCrypt hash.
- The password is not written to the log. Officer and public accounts are not seeded.
- If no administrator exists and any bootstrap value is missing or invalid, the application stops.

Remove the four `DRRAS_ADMIN_BOOTSTRAP_*` lines from `.env.prod` after the administrator can sign in, then recreate the application container:

```bash
docker compose --env-file .env.prod up -d --force-recreate app
```

Do this even though a later start will not change the existing administrator. Until the process is recreated, the password remains in that process environment.

## Health checks

| Request | Who can call it | What it reports |
|---|---|---|
| `GET /actuator/health/liveness` | Anyone | Process liveness. It does not check the database. |
| `GET /actuator/health/readiness` | Anyone | Readiness, including the database connection. |
| `GET /actuator/health` | Anyone | Overall status, with component details hidden. |

```bash
curl -fsS http://127.0.0.1:8080/actuator/health/liveness
curl -fsS http://127.0.0.1:8080/actuator/health/readiness
curl -fsS http://127.0.0.1:8080/actuator/health
```

`/actuator/env`, `/actuator/beans`, `/actuator/health/db`, and every other actuator path are denied. The Compose health check and the image health check both call readiness.

## Rate limiting

Three public write endpoints are limited per direct client address, in one-minute windows:

- `POST /api/v1/auth/login`: 10
- `POST /api/v1/auth/register`: 5
- anonymous `POST /api/v1/victim-requests`: 10

Authenticated `ADMIN` and `OFFICER` calls that create a victim request are not counted. No other path is limited. A limited caller receives HTTP 429 with the usual `status`, `message`, and `data` JSON fields.

The limiter uses the socket address from the connection. It does not read `X-Forwarded-For`, `X-Real-IP`, or `Forwarded`. Production also sets `server.forward-headers-strategy=none`. A reverse proxy in front of this one application process needs a trusted-proxy change that this deployment does not enable. Limits are kept in memory for that single process.

## Logging

The `prod` profile uses INFO logging. Hibernate SQL, formatted SQL, and JDBC bind values are off. Security logging is WARN, so authentication debug output is not written. Hikari is left at INFO and does not log the database password. Actuator environment and heap-dump endpoints are disabled. Client error responses do not include a stack trace.

## What not to run

- `scripts/setup-dev-db.sh` drops `drras_db`. It is a local development tool.
- `lk.ijse.drras.db.DrrasDatabaseMigrate` refuses every database other than local `drras_db` and only rehearses the historical V2 migration.
- Do not set Flyway to migrate during `DrrasApplication` startup.
