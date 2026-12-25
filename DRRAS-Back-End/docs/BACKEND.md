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
| `GROQ_API_KEY` | Optional Groq model narrator. Empty means the assistant returns the recorded answer only. |
| `OPENWEATHER_API_KEY` | Optional OpenWeather key. The dashboard records a current-location observation when it is set. |
| `BREVO_SMTP_USERNAME`, `BREVO_SMTP_KEY` | Brevo SMTP login and SMTP key. When both are set and `MAIL_HOST` is empty, the API uses `smtp-relay.brevo.com`. |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` | Generic SMTP fallback. Empty `MAIL_HOST` with no Brevo credentials still lets the application start. |
| `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS` | SMTP authentication and STARTTLS. Defaults are `true` and port `587`. STARTTLS is required when it is enabled. |
| `MAIL_FROM`, `MAIL_FROM_NAME` | Sender address and display name. The address defaults to `MAIL_USERNAME`, not to the Brevo login. The display name defaults to `DRRAS`. |
| `FRONTEND_BASE_URL` | Public site origin used in password-reset links. Spring maps it to `app.frontend.url`. Development default is `http://localhost:5173`. |
| `PAYHERE_MERCHANT_ID`, `PAYHERE_MERCHANT_SECRET` | PayHere sandbox credentials. Both empty keeps card checkout off. Never commit the secret. |
| `PAYHERE_SANDBOX`, `PAYHERE_LIVE_ENABLED`, `PAYHERE_CHECKOUT_URL` | Sandbox is the default (`true` / `false` / `https://sandbox.payhere.lk/pay/checkout`). Live also requires `PAYHERE_LIVE_ENABLED=true` and `https://www.payhere.lk/pay/checkout`. |
| `PAYHERE_NOTIFY_URL`, `PAYHERE_RETURN_URL`, `PAYHERE_CANCEL_URL` | Public HTTPS callback URLs. Required once a merchant id is set. PayHere cannot call localhost. |
| `DEV_ADMIN_PASSWORD`, `DEV_OFFICER_PASSWORD`, `DEV_PUBLIC_PASSWORD` | Dev-profile seed passwords. 6 to 100 characters with a letter and a digit. |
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
| 12 | `V12__donor_account_and_card_payment.sql` | Donor account link and card brand |
| 13 | `V13__team_package_assignment.sql` | Aid package carried by a response team |
| 14 | `V14__password_reset_token.sql` | Hashed, single-use password reset tokens |
| 15 | `V15__payhere_payment_status.sql` | Payment status and PayHere payment id |
| 16 | `V16__donation_receipt_email.sql` | Receipt email status and sent time |

`DrrasSchemaMigrate` is the production migration command. `DrrasDatabaseMigrate` only rehearses the historical V2 migration on local `drras_db`.

On a new Compose volume, `docker/mysql/init/01-privileges.sh` runs during MySQL's first start. That temporary server has no TCP port, so the script connects through `/var/run/mysqld/mysqld.sock`. It leaves `drras_migrator` able to change the schema and `drras_app` able to `SELECT`, `INSERT`, `UPDATE`, and `DELETE`.

## API

Successful JSON responses use `status`, `message`, and `data`. List endpoints return the full list when `page` and `size` are omitted, and a page when both are present. Delete is limited to `ADMIN`.

| Caller | Access |
|---|---|
| Anonymous | `POST /api/v1/auth/login`, `POST /api/v1/auth/register`, `POST /api/v1/auth/forgot-password`, `POST /api/v1/auth/reset-password`, `POST /api/v1/victim-requests`, `POST /api/v1/weather-data/current`, `POST /api/v1/chat/message`, `POST /api/v1/ai/chat`, `POST /api/v1/donation-payments/payhere/notify`, and GET on alerts, disaster events, disaster zones, shelters, damage reports, and weather. Health probes are also public. |
| Signed-in user | Logout, create a donor, start a card checkout, read that donor's card payment status, download that donor's confirmed donation receipt, and `POST /api/v1/decision-support/assist`. |
| `ADMIN` or `OFFICER` | Operational reads and writes, including `/api/v1/geo-map/**` and the decision-support reads. |
| `ADMIN` | `/api/v1/users/**`, every `DELETE`, and donation-payment writes. |
| Anyone else | Denied. |

Public reads omit personal data. Victim map markers do not include a name or phone number. Zone polygons are not on public reads.

The main resources are:

- `/api/v1/auth` - login, register, logout, forgot password, and reset password
- `/api/v1/users` - administrator account management
- `/api/v1/disaster-events` and `/api/v1/disaster-zones` - disasters, affected areas, calculated risk, and manual risk override
- `/api/v1/victim-requests` - public registration, staff emergency registration, status changes, and linked people
- `/api/v1/people`, `/api/v1/households` - people without logins, and households
- `/api/v1/geo-locations` and `/api/v1/geo-map` - stored places and staff map layers for victims, zones, disasters, shelters, inventory, weather, and locations
- `/api/v1/shelters` and `/api/v1/shelter-residents` - shelter registration, check-in, check-out, and transfer
- `/api/v1/rescue-teams`, `/api/v1/rescue-missions`, `/api/v1/rescue-updates`
- `/api/v1/resources` and `/api/v1/inventory` - catalogue, stock, receipts, reservations, allocation, transfer, and adjustment
- `/api/v1/donors`, `/api/v1/donations`, `/api/v1/donations/{id}/receipt`, `/api/v1/donation-items`, `/api/v1/donation-payments`
- `/api/v1/aid-packages`, `/api/v1/aid-package-items`, `/api/v1/aid-distributions` - create, dispatch, deliver, confirm, and cancel
- `/api/v1/alerts`, `/api/v1/damage-reports`, `/api/v1/weather-data`, `/api/v1/reports/disasters/{id}`
- `/api/v1/decision-support/risks`, `/priorities`, `/shortages`, `/allocations`, and `/assist` - advisory only
- `/api/v1/chat/message` - recorded public decision support. `/api/v1/ai/chat` explains that same public brief. Neither endpoint returns staff operational records. Officers still receive priorities, shortages, and allocation advice from `POST /api/v1/decision-support/assist`.

Anonymous login is limited to 10 requests a minute, registration and forgot-password to 5, reset-password to 10, anonymous victim requests to 10, current-weather recording to 6, recorded assistant questions to 12, and narrated assistant questions to 4. The limiter uses the connection address. Current weather stays limited for signed-in callers because each call can reach OpenWeather. Narration stays limited for every caller because it can reach Groq.

## Password reset

`POST /api/v1/auth/forgot-password` accepts `{ "email" }`. A nonempty address is trimmed and checked against registered accounts first. An unknown address receives `This email is not registered`, including when SMTP is unavailable. For a registered address with SMTP and the frontend URL configured, the API returns `If an account exists for that email, a password reset link has been sent.` even if email delivery fails; a failed delivery is logged and its token is discarded. If SMTP or the frontend URL is not configured, it returns `Password reset email is temporarily unavailable. Try again later.` The SMTP error is not returned.

For a registered address, the API generates 32 random bytes with `SecureRandom`, emails that token once, and stores only its SHA-256 hex digest in `password_reset_token`. The link is `{app.frontend.url}/reset-password?token=...`, which is `{FRONTEND_BASE_URL}/reset-password?token=...` when that variable is set, and expires after 20 minutes (`drras.password-reset.ttl`). A newer request invalidates older unused links for that account. The raw token is not written to the database, the API response, or the log.

`POST /api/v1/auth/reset-password` accepts `{ "token", "newPassword", "confirmPassword" }`. The new password uses the existing rule: 6 to 100 characters with a letter and a digit. The password is stored with the existing BCrypt encoder. A successful reset marks the token used and increments `users.token_version`, so JWTs issued before the change are rejected. An invalid, expired, or already-used token is rejected and does not change the password.

## Email

`EmailService` sends transactional mail through Spring `JavaMailSender`. Password reset uses it now. Donation receipts use the same transport. Message text stays in the caller. The password-reset message is HTML plus a plain-text fallback. The shared HTML shell is `TransactionalEmailHtml`. The header logo is the public image `https://drras.akilaabeysekara.com/images/drras-logo.png`, so the message does not carry a separate logo file that mobile mailboxes can offer as a download. A verified monetary receipt also attaches `DRRAS-Donation-Receipt.pdf`, generated in memory from the stored donation, donor, and payment. Officer-verified cash and manual card donations send that confirmed PDF after verification. The same PDF is available from `GET /api/v1/donations/{id}/receipt` to the owning donor and to staff.

Brevo is the SMTP relay. Do not commit the SMTP key. In the Brevo SMTP settings, the host is `smtp-relay.brevo.com`, the port is `587`, and encryption is STARTTLS. Put the SMTP login in `BREVO_SMTP_USERNAME` and the SMTP key in `BREVO_SMTP_KEY`. When those two are set and `MAIL_HOST` is empty, the API selects that relay. `MAIL_USERNAME` and `MAIL_PASSWORD` remain a generic fallback and are used only when the Brevo pair is empty.

`MAIL_FROM` must be an address on the authenticated domain `mail.drras.akilaabeysekara.com`, for example `noreply@mail.drras.akilaabeysekara.com`. The Brevo SMTP login is not a valid From address. `MAIL_FROM_NAME` defaults to `DRRAS`. Set `FRONTEND_BASE_URL` to the public site origin, for example `https://drras.akilaabeysekara.com`, with no path. The Reset Password button and the fallback text link both use that origin.

`MAIL_SMTP_AUTH` and `MAIL_SMTP_STARTTLS` default to `true`. Connection, read, and write timeouts are 5 seconds. Logs record that a message was accepted or the exception type. They do not record the SMTP key, the message body, or the reset token.

Local testing without SMTP: leave `MAIL_HOST` empty, leave `BREVO_SMTP_USERNAME` empty, start the API, and submit Forgot Password. Registered addresses show the temporary-unavailable message; unknown addresses show `This email is not registered`. After SMTP is set, request a link, open it, choose a new password, and sign in. An older session token no longer works.

Automated tests mock `JavaMailSender`. They do not contact Brevo. A live SMTP check is a separate manual login against `smtp-relay.brevo.com:587` and must not print the key.

Startup does not apply `V14__password_reset_token.sql`, `V15__payhere_payment_status.sql`, or `V16__donation_receipt_email.sql`. An existing database must have those files applied before the next start, or startup stops on the pending migration. The Compose migrate service applies them. `DrrasSchemaMigrate` does not target the local development database.

Card checkout is documented in [PAYHERE.md](PAYHERE.md).

## Testing

From `DRRAS-Back-End`, with Java 21:

```bash
./mvnw test
./mvnw verify
```

`./mvnw test` runs the unit and slice tests. `./mvnw verify` also runs the `*IT` classes against one Testcontainers MySQL 8 database. Docker must be available for the integration tests. Those tests do not use `drras_db` or the Compose volume.

The unit tests cover services, security rules, JWT, password policy, exceptions, decision support, and geography. The integration tests cover Flyway, startup refusal when migration history has failed, victim registration, shelter occupancy, inventory, rescue, and donation aid.

Frontend tests are documented in the frontend README.
