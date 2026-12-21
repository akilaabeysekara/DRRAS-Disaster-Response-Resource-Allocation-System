# DRRAS production deployment

This deployment runs the API and a new MySQL 8.0 database in Docker Compose. The database data is stored in the named volume `drras_mysql_data`. That volume is not the host MySQL server and it is not `drras_db`.

The development database `drras_db` stays where `scripts/setup-dev-db.sh` created it. Do not point this stack at it, do not publish container port 3306, and do not run `scripts/setup-dev-db.sh` or `lk.ijse.drras.db.DrrasDatabaseMigrate` as part of deployment. `DrrasDatabaseMigrate` is the local V2 rehearsal tool. It is locked to `drras_db` on `127.0.0.1` and to a fixed local backup. The production command is `lk.ijse.drras.db.DrrasSchemaMigrate`.

The container image runs as the non-root user `drras` and defaults to the `prod` profile. It does not contain `.env` or any secret.

## Environment configuration

Create a gitignored `.env.prod` next to `docker-compose.yml`. Docker Compose must be started with `--env-file .env.prod` so the development `.env` is not used for interpolation.

```properties
DRRAS_MYSQL_PASSWORD=replace-with-a-long-random-password
DRRAS_MYSQL_ROOT_PASSWORD=replace-with-a-different-long-random-password
DRRAS_MYSQL_MIGRATOR_PASSWORD=replace-with-a-third-long-random-password
DRRAS_JWT_SECRET=replace-with-at-least-32-bytes-of-random-data
DRRAS_CORS_ALLOWED_ORIGINS=https://akilaabeysekara.com,https://drras-frontend.vercel.app,https://drras.akilaabeysekara.com
DRRAS_JWT_EXPIRATION_MS=86400000
DRRAS_GROQ_API_KEY=
DRRAS_OPENWEATHER_API_KEY=
BREVO_SMTP_USERNAME=
BREVO_SMTP_KEY=
DRRAS_MAIL_HOST=
DRRAS_MAIL_PORT=587
DRRAS_MAIL_USERNAME=
DRRAS_MAIL_PASSWORD=
DRRAS_MAIL_FROM=noreply@mail.drras.akilaabeysekara.com
DRRAS_MAIL_FROM_NAME=DRRAS
DRRAS_FRONTEND_BASE_URL=https://drras.akilaabeysekara.com

DRRAS_ADMIN_BOOTSTRAP_USERNAME=prod_admin
DRRAS_ADMIN_BOOTSTRAP_EMAIL=admin@your-domain.example
DRRAS_ADMIN_BOOTSTRAP_PHONE=0712345678
DRRAS_ADMIN_BOOTSTRAP_PASSWORD=replace-with-12-or-more-characters-including-a-letter-and-a-digit

# Optional PayHere sandbox. Leave the merchant values empty to keep card checkout off.
# Live mode is PAYHERE_SANDBOX=false, PAYHERE_LIVE_ENABLED=true, and the live checkout URL.
# See docs/PAYHERE.md. Do not put the merchant secret in the frontend build.
PAYHERE_MERCHANT_ID=
PAYHERE_MERCHANT_SECRET=
PAYHERE_SANDBOX=true
PAYHERE_LIVE_ENABLED=false
PAYHERE_CHECKOUT_URL=https://sandbox.payhere.lk/pay/checkout
PAYHERE_NOTIFY_URL=
PAYHERE_RETURN_URL=
PAYHERE_CANCEL_URL=
```

`DRRAS_JWT_SECRET` can be generated with `openssl rand -base64 64`. Changing it invalidates every issued token.

The Compose file maps those values into the application environment:

| Application variable | Purpose |
|---|---|
| `SPRING_PROFILES_ACTIVE=prod` | Requires `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, and `CORS_ALLOWED_ORIGINS`. There is no localhost or root fallback. |
| `DB_URL` | `jdbc:mysql://mysql:3306/drras?createDatabaseIfNotExist=false` inside the Compose network. |
| `DB_USERNAME` / `DB_PASSWORD` | The application user `drras_app` on the API. The one-shot migrate service uses `drras_migrator` and `DRRAS_MYSQL_MIGRATOR_PASSWORD`. |
| `CORS_ALLOWED_ORIGINS` | Comma-separated explicit frontend origins. Whitespace is trimmed. Credentials stay disabled. Include both `https://drras-frontend.vercel.app` and `https://drras.akilaabeysekara.com` so either Vercel host can call the same API. |
| `ADMIN_BOOTSTRAP_*` | First administrator only. See below. |
| `OPENWEATHER_API_KEY` | Optional. Mapped from `DRRAS_OPENWEATHER_API_KEY`. Empty leaves weather recording to stored observations. |
| `BREVO_SMTP_USERNAME`, `BREVO_SMTP_KEY` | Brevo SMTP login and key. Passed through with the same names. When both are set and `DRRAS_MAIL_HOST` is empty, the API uses `smtp-relay.brevo.com`. |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM`, `MAIL_FROM_NAME` | Generic SMTP fallback, mapped from `DRRAS_MAIL_*`. Empty host and empty Brevo credentials still start the API. Password reset then returns the same temporary-unavailable message for every address. |
| `FRONTEND_BASE_URL` | Public site origin for reset links, mapped from `DRRAS_FRONTEND_BASE_URL` onto `app.frontend.url`. Compose defaults to `http://127.0.0.1:4173`. The Vercel frontend uses `https://drras.akilaabeysekara.com`. |
| `PAYHERE_*` | Optional card checkout. Empty merchant id leaves it off. Sandbox is the default. See [PAYHERE.md](PAYHERE.md). |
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

`DrrasSchemaMigrate` is the production command. It reads `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`, and it applies pending files under `classpath:db/migration` only when `DRRAS_APPLY_MIGRATIONS` is exactly `true`. It refuses a failed Flyway history, refuses `createDatabaseIfNotExist=true`, refuses a URL that embeds a password, refuses the database name `drras_db`, and refuses every loopback host (`localhost`, `127.0.0.1`, `::1`, and `0.0.0.0`). It does not call `clean` or `repair`, and it does not call `DrrasDatabaseMigrate`.

If startup finds a pending migration, the error names `DrrasSchemaMigrate`. It also says not to use `DrrasDatabaseMigrate`, which remains the local V2 rehearsal tool.

The migrate service is that command:

```bash
docker compose --env-file .env.prod run --rm migrate
```

A current schema prints `SCHEMA_CURRENT=true` and leaves the data in place. Pending work prints `SCHEMA_MIGRATED=` and the applied versions. The database URL and password are not printed.

If Flyway history contains a failed migration, restore a backup. Do not repair or retry from the application.

## Backup and restore

Back up the Compose database from the host. The scripts talk only to the Compose `mysql` service. They do not start a host MySQL client, and they do not read or write host `drras_db`.

```bash
./scripts/backup-compose-db.sh backups/drras-backup.sql
./scripts/restore-compose-db.sh --yes backups/drras-backup.sql
```

`DRRAS_ENV_FILE` selects an env file other than `.env.prod`. A backup path, restore path, or env-file path whose name contains `drras_db` is refused. The scripts do not inspect the contents of the env file. The database they use is the Compose database named by `MYSQL_DATABASE`, which is `drras`.

The database password is passed to the client inside the container through `MYSQL_PWD`, not on the command line. Quotes and other characters in that password are preserved. A password that contains a newline is not supported. A failed backup removes its temporary file and does not create or replace the requested backup file. Restore requires `--yes` and replaces data only in the Compose database. Do not import that backup with a host `mysql` client pointed at `drras_db`. Take a fresh backup before running the migrate service against a database that already contains data.

An off-host copy uses a directory the operator already mounts outside this repository and outside the Compose volume. The script does not upload anywhere and does not use cloud credentials.

```bash
DRRAS_BACKUP_OFFHOST_DIR=/mnt/drras-backups ./scripts/backup-offhost.sh
```

Schedule that command with the operator's own timer. Restoring that file still uses `scripts/restore-compose-db.sh --yes`. A volume created before privilege separation must run `scripts/separate-db-privileges.sh` once after the MySQL container is recreated with `DRRAS_MYSQL_MIGRATOR_PASSWORD`, or the backup user cannot be assumed to be `drras_app` with only data privileges. New volumes apply that separation during the first database start.

The application also refuses to start on the `prod` profile when `DB_URL` embeds credentials in the authority or in a `password` query parameter, when it points at a loopback host or at `drras_db`, when the database user is `root`, when `JWT_SECRET` or `DB_PASSWORD` is missing or still a documented placeholder, when `prod` and `dev` are both active, or when `CORS_ALLOWED_ORIGINS` is blank or contains a wildcard. The refused values are not written to the log.

## Administrator initialization

Registration cannot create an `ADMIN` account. On the `prod` profile, `ProdAdminBootstrap` runs after the schema is valid:

- If any `ADMIN` already exists, it does nothing. A leftover bootstrap password does not reset that account.
- If none exists, `ADMIN_BOOTSTRAP_USERNAME`, `ADMIN_BOOTSTRAP_EMAIL`, `ADMIN_BOOTSTRAP_PHONE`, and `ADMIN_BOOTSTRAP_PASSWORD` are required. The password must be 6 to 100 characters. The username, email, and phone use the same shape as a normal user. The account is created through `UserService.createUser`, which stores a BCrypt hash.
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

Public write endpoints are limited per direct client address, in one-minute windows:

- `POST /api/v1/auth/login`: 10
- `POST /api/v1/auth/register`: 5
- `POST /api/v1/auth/forgot-password`: 5
- `POST /api/v1/auth/reset-password`: 10
- anonymous `POST /api/v1/victim-requests`: 10
- `POST /api/v1/weather-data/current`: 6

Authenticated `ADMIN` and `OFFICER` calls that create a victim request are not counted. Current weather stays limited for every caller. No other path is limited. A limited caller receives HTTP 429 with the usual `status`, `message`, and `data` JSON fields.

The limiter uses the socket address from the connection. It does not read `X-Forwarded-For`, `X-Real-IP`, or `Forwarded`. Production also sets `server.forward-headers-strategy=none`. A reverse proxy in front of this one application process needs a trusted-proxy change that this deployment does not enable. This Compose file runs one application container, so the limits stay in that process. A second instance is not part of this deployment, and there is no shared limiter.

## Logging

The `prod` profile uses INFO logging. Hibernate SQL, formatted SQL, and JDBC bind values are off. Security logging is WARN. Login success and failure are logged with the account email, never with the password or token. Rejected unauthenticated and unauthorized requests are logged with the method and path, and the query string is omitted. Hikari is left at INFO and does not log the database password. Actuator environment and heap-dump endpoints are disabled. Client error responses do not include a stack trace.

Responses include `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer`, a `Content-Security-Policy` of `default-src 'none'`, and a `Permissions-Policy` that disables camera, microphone, and geolocation. CORS still allows only the configured origins and does not accept `*`.

Production also sets an 8KB header limit, a 2MB request body limit, a 20 second Tomcat connection timeout, graceful shutdown, and an explicit Hikari pool. `open-in-view` is off in the production profile, so a production request does not hold a database connection after its transaction ends. Development keeps the platform default. A rejected rate-limited request includes `Retry-After` set to the remaining seconds in that client's current one-minute window, and never less than one second. TLS and `Strict-Transport-Security` belong on the reverse proxy. This process does not trust forwarded headers, so it does not emit HSTS for the plain HTTP listener.

The optional file `docker-compose.tls.yml` publishes ports 80 and 443 and terminates TLS with the operator's certificate files `deploy/certs/fullchain.pem` and `deploy/certs/privkey.pem`. Those files are not in the repository. Start it with the main file:

```bash
docker compose --env-file .env.prod -f docker-compose.yml -f docker-compose.tls.yml up -d --build
```

The proxy sends `Strict-Transport-Security`. `/api/` is forwarded to the API, including `POST /api/v1/donation-payments/payhere/notify`. Every other path is forwarded to the frontend container. That container serves the React application and falls back to `index.html`, so `/donations/payment/return` and `/donations/payment/cancel` stay client routes. Rate limits see the proxy's address because forwarded headers stay disabled. Leave this file out until the certificates exist.

For `https://akilaabeysekara.com`, build and start with the same origin on the API and the site. Do not point PayHere at a subdomain.

```properties
DRRAS_PUBLIC_API_URL=https://akilaabeysekara.com
DRRAS_CORS_ALLOWED_ORIGINS=https://akilaabeysekara.com,https://drras-frontend.vercel.app,https://drras.akilaabeysekara.com
DRRAS_FRONTEND_BASE_URL=https://drras.akilaabeysekara.com
```

`DRRAS_PUBLIC_API_URL` is baked into the frontend image at build time. The local Compose default remains `http://127.0.0.1:8080` when that variable is empty, because the site on port 4173 is a different origin from the API on port 8080.

`./scripts/check-readiness.sh` exits 0 when `GET /actuator/health/readiness` succeeds. Point a timer the operator already runs at that script. This deployment does not open a paging account or send notifications.

Containers start with `no-new-privileges`. MySQL disables `LOCAL INFILE` and host-name resolution, and it still has no published port. On a new volume, `docker/mysql/init/01-privileges.sh` grants schema changes to `drras_migrator` and leaves `drras_app` with `SELECT`, `INSERT`, `UPDATE`, and `DELETE`. The script connects through `/var/run/mysqld/mysqld.sock` because the first-start temporary server does not listen on TCP. The migrate service connects as `drras_migrator`. The API connects as `drras_app`. A volume created earlier does not rerun init scripts; recreate the MySQL container so it receives `DRRAS_MYSQL_MIGRATOR_PASSWORD`, then run `./scripts/separate-db-privileges.sh` once. The migrator password must not contain a single quote or a newline.

## Frontend

Build the React application with the API origin the browser will call:

```bash
VITE_API_BASE_URL=https://akilaabeysekara.com npm run build
```

Serve the `dist` directory as a static site. Set `DRRAS_CORS_ALLOWED_ORIGINS` to that site's exact origin before the API starts. A wildcard is refused.

On this machine the API is http://127.0.0.1:8080. The frontend image was built with `VITE_API_BASE_URL=http://127.0.0.1:8080` and is served by `drras-frontend` at http://127.0.0.1:4173. `.env.prod` allows `https://akilaabeysekara.com`, `https://drras-frontend.vercel.app`, `https://drras.akilaabeysekara.com`, `http://127.0.0.1:4173`, and `http://localhost:4173`. The two local origins keep that preview working. A public Vercel build still needs `VITE_API_BASE_URL` set to the public API origin before it is built. Password-reset emails use `DRRAS_FRONTEND_BASE_URL`, which is the Vercel site origin.

The volume `drras_mysql_data` was created empty, migrations 1 through 15 succeeded, and `scripts/seed-realistic-data.sql` was applied to the Compose database only. The production administrator can sign in. The four `DRRAS_ADMIN_BOOTSTRAP_*` values were then removed from `.env.prod`, and the API container was recreated. Those variables are empty in the API process. A restart of MySQL and the API kept the volume, the Flyway history, and the administrator. The host MySQL service was not used.

TLS is not enabled: `deploy/certs/` has no certificate files. DigitalOcean is not provisioned from this machine, and `akilaabeysekara.com` still resolves to Namecheap parking. PayHere sandbox remains enabled and live mode remains off. A real sandbox payment needs the public HTTPS notify URL on `akilaabeysekara.com`. Do not point PayHere at `drras.akilaabeysekara.com`.

Public registration, password reset, and later password changes require 6 to 100 characters with a letter and a digit. `POST /api/v1/auth/logout` and a password change, including a completed reset, increment `users.token_version`. New tokens carry that version. An older token with a different version is treated as anonymous. Tokens issued before this column existed have no version claim and remain valid until they expire.

## Password reset email

Password reset uses the SMTP settings above. An empty `DRRAS_MAIL_HOST` together with an empty `BREVO_SMTP_USERNAME` still starts the stack. Forgot-password checks the address first: an unknown address receives `This email is not registered`, including when SMTP is unavailable. A registered address receives the temporary-unavailable message if SMTP is not configured.

Brevo is a normal SMTP relay. DRRAS does not call a Brevo API. The account already uses host `smtp-relay.brevo.com`, port `587`, STARTTLS, and the authenticated domain `mail.drras.akilaabeysekara.com`. Put the existing SMTP login and SMTP key in `.env.prod`. Do not create a new key for this step.

```properties
BREVO_SMTP_USERNAME=your-brevo-smtp-login
BREVO_SMTP_KEY=replace-with-the-brevo-smtp-key
DRRAS_MAIL_FROM=noreply@mail.drras.akilaabeysekara.com
DRRAS_MAIL_FROM_NAME=DRRAS
DRRAS_MAIL_SMTP_AUTH=true
DRRAS_MAIL_SMTP_STARTTLS=true
DRRAS_FRONTEND_BASE_URL=https://drras.akilaabeysekara.com
```

`DRRAS_MAIL_FROM` must be an address on `mail.drras.akilaabeysekara.com`. The SMTP login is not that address. `DRRAS_MAIL_HOST` can stay empty: the Brevo username and key select `smtp-relay.brevo.com`. The older `DRRAS_MAIL_USERNAME` and `DRRAS_MAIL_PASSWORD` pair still works when the Brevo pair is empty.

Restart the API container after changing `.env.prod`. The reset link is `{DRRAS_FRONTEND_BASE_URL}/reset-password?token=...` and expires after 20 minutes. The Reset Password button and the fallback text link use that same URL. The database stores the SHA-256 hash of the token. The raw token is not stored, returned by the API, or written to the log. A successful reset increments `token_version`, so sessions issued before the change stop working.

## What not to run

- `scripts/setup-dev-db.sh` drops `drras_db`. It is a local development tool.
- `lk.ijse.drras.db.DrrasDatabaseMigrate` refuses every database other than local `drras_db` and only rehearses the historical V2 migration.
- Do not set Flyway to migrate during `DrrasApplication` startup.
