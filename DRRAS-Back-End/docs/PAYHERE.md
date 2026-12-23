# PayHere sandbox card donations

DRRAS sends the donor to PayHere Checkout. PayHere collects the card number, expiry, and security code. DRRAS never receives those values and does not store them.

This integration is ready for sandbox testing. It is not production-ready until a real PayHere sandbox payment has been completed, including a notification that DRRAS accepts and a receipt that Brevo delivers.

Cash donations and manual ledger payments are unchanged. An officer still verifies those. A card donation is confirmed only by a PayHere notification whose checksum, merchant, amount, and currency match the pending payment.

## What you configure

Copy the PayHere block in `.env.example` into the gitignored `.env`. The merchant id and merchant secret come from the PayHere Sandbox Merchant Portal. Do not commit them, and do not put them in any `VITE_` variable.

| Variable | Sandbox value |
|---|---|
| `PAYHERE_MERCHANT_ID` | Sandbox merchant id |
| `PAYHERE_MERCHANT_SECRET` | Sandbox merchant secret |
| `PAYHERE_SANDBOX` | `true` |
| `PAYHERE_LIVE_ENABLED` | `false` |
| `PAYHERE_CHECKOUT_URL` | `https://sandbox.payhere.lk/pay/checkout` |
| `PAYHERE_NOTIFY_URL` | Public HTTPS API URL ending in `/api/v1/donation-payments/payhere/notify` |
| `PAYHERE_RETURN_URL` | Public HTTPS frontend URL ending in `/donations/payment/return` |
| `PAYHERE_CANCEL_URL` | Public HTTPS frontend URL ending in `/donations/payment/cancel` |

Leave `PAYHERE_MERCHANT_ID` empty and the API starts with card checkout disabled.

The current sandbox test path uses the Vercel frontends and the ngrok tunnel. `PAYHERE_NOTIFY_URL` must be the live ngrok HTTPS origin plus `/api/v1/donation-payments/payhere/notify`. `PAYHERE_RETURN_URL` and `PAYHERE_CANCEL_URL` must be a Vercel frontend origin plus `/donations/payment/return` and `/donations/payment/cancel`. When the checkout request carries an allowed frontend `Origin`, DRRAS keeps that origin on the return and cancel URLs so the donor session stays on the same host. `https://akilaabeysekara.com` currently returns a Firebase 404 for those three paths, so it cannot receive PayHere callbacks until that host serves DRRAS again. PayHere previously approved `akilaabeysekara.com` and rejected `drras.akilaabeysekara.com`. A tunnel or Vercel host works only if PayHere accepts that host for the sandbox merchant. `mail.drras.akilaabeysekara.com` is only the Brevo From domain and is not a PayHere host.

The API refuses localhost, `127.0.0.1`, and plain HTTP when PayHere is enabled. PayHere cannot deliver a notification to a laptop directly.

Sandbox mode rejects the live checkout URL. Live mode requires all of these together:

- `PAYHERE_SANDBOX=false`
- `PAYHERE_LIVE_ENABLED=true`
- `PAYHERE_CHECKOUT_URL=https://www.payhere.lk/pay/checkout`
- live merchant credentials
- the same public HTTPS callback URLs, pointed at the production API and frontend

Do not turn live mode on until the sandbox callback has been tested.

## Checkout

1. The donor signs in with a public account.
2. `POST /api/v1/donation-payments/card` checks the amount and currency, uses the donor email and phone, and uses a first and last name from the account name. An LKR card donation must be at least `50.00`. A lower LKR amount is rejected before a pending payment is created. The LKR minimum is not applied to USD. A one-word account name must be typed on the form. Address, city, and country are sent to PayHere and are not stored as donor columns.
3. DRRAS creates a pending monetary donation and a pending card payment with an order id such as `DRRASabc…`.
4. The response contains the checkout URL and the form fields, including the hash. It does not contain the merchant secret or any card number.
5. The browser POSTs that form to PayHere. The hash is:

```text
UPPERCASE(MD5(merchant_id + order_id + amount + currency + UPPERCASE(MD5(merchant_secret))))
```

The amount is two decimal places, for example `1500.00`, formatted without a locale-specific comma.

No receipt is sent at this step.

## Notification

PayHere POSTs `application/x-www-form-urlencoded` to the notify URL. That route does not require a DRRAS login. Every other payment route stays protected.

DRRAS checks, in order:

1. Merchant id matches the configured id.
2. `md5sig` matches:

```text
UPPERCASE(MD5(merchant_id + order_id + payhere_amount + payhere_currency + status_code + UPPERCASE(MD5(merchant_secret))))
```

The amount and status code are the strings PayHere sent. The comparison does not stop at the first different character when the lengths match.

3. The order id exists and belongs to a card checkout.
4. The amount and currency match the stored payment.
5. `custom_1` and `custom_2`, when present, match the donation id and payment id.

A failed check does not change the payment or the donation.

| PayHere code | DRRAS payment | Donation |
|---|---|---|
| `2` | `SUCCESS` | `VERIFIED` when it was still pending. One receipt is emailed after the database commit. |
| `0` | stays `PENDING` | stays `PENDING`. No receipt. |
| `-1` | `CANCELLED` | `REJECTED`. No receipt. |
| `-2` | `FAILED` | `REJECTED`. No receipt. |
| `-3` | `CHARGEDBACK` | `REJECTED`, including when it had already been verified. No second receipt. |

A repeated notification for the same status does not add another event or another receipt. A failure after success is rejected. Only a chargeback moves a successful payment.

The receipt uses the existing Brevo SMTP mailer. After the verified payment commits, DRRAS sends one HTML receipt with the donor name, amount, currency, masked payment method, PayHere payment reference, donation reference, payment time, and status `SUCCESSFUL / VERIFIED`. The same message attaches `DRRAS-Donation-Receipt.pdf`, generated in memory from the stored records. Officer-verified cash and manual card donations send that confirmed PDF receipt after verification. The earlier pending cash email does not attach a confirmed receipt. A full card number is reduced to the last four digits before it is saved. Expiry and the merchant secret are not saved or emailed. The payment row stores `receipt_email_status` so a repeated notification does not send another receipt. If the donor email is missing or invalid, the mail server rejects the message, or the PDF cannot be generated, the payment stays confirmed and `receipt_email_status` records the failure.

Cash and manual card rows keep status `RECORDED`. Their receipt is still sent when the officer or administrator records the payment, and an officer can still verify that donation. A pending, failed, cancelled, or charged-back card payment cannot be verified as received funds.

## Local callback

PayHere’s servers must reach the notify URL. `http://localhost:8080` will not receive the callback.

For the current Vercel and ngrok sandbox path the notify URL is the live tunnel origin plus:

```text
/api/v1/donation-payments/payhere/notify
```

Return and cancel are the Vercel pages `/donations/payment/return` and `/donations/payment/cancel`. DRRAS appends `order_id`. Those pages call `GET /api/v1/donation-payments/card/{orderId}` with the donor’s token. They do not treat the redirect, or any status query parameter, as success. Do not point these three URLs at `https://akilaabeysekara.com` while that host returns a Firebase 404.

Apply `V15__payhere_payment_status.sql` and `V16__donation_receipt_email.sql` before starting an existing database. Startup does not migrate. The Compose migrate service applies them. `DrrasSchemaMigrate` does not target the local development database.

`POST /api/v1/donation-payments/card` returns `PayHere is not configured` until the merchant values and the three HTTPS URLs are set.

## Sandbox through an HTTPS tunnel

Use this only to test PayHere before the API has its own public host. Do not hardcode a temporary tunnel URL in the repository.

1. Keep the API on `http://127.0.0.1:8080`. Do not publish MySQL.
2. Start a tunnel: `ngrok http 8080`. Copy the HTTPS forwarding URL. It changes when a free tunnel restarts.
3. Set these for that run only. `PAYHERE_NOTIFY_URL` is the tunnel URL plus `/api/v1/donation-payments/payhere/notify`. `PAYHERE_RETURN_URL` and `PAYHERE_CANCEL_URL` are the Vercel pages `/donations/payment/return` and `/donations/payment/cancel`. `CORS_ALLOWED_ORIGINS` and `FRONTEND_BASE_URL` are the Vercel origin.
4. Recreate only the API container so it reads the new values. Do not recreate or delete the MySQL volume.
5. Set the Vercel variable `VITE_API_BASE_URL` to the same tunnel origin and redeploy the frontend. The browser calls that origin. PayHere calls the notify URL on the tunnel.
6. Keep `PAYHERE_SANDBOX=true` and `PAYHERE_LIVE_ENABLED=false`.

PayHere previously approved `akilaabeysekara.com` for this merchant. A tunnel host or a Vercel host works only if PayHere accepts that host for the sandbox merchant. If checkout or the notification is rejected for the domain, the tunnel test cannot finish until PayHere allows the host.

The Vercel project needs the SPA rewrite in `vercel.json` so `/donations/payment/return` and `/donations/payment/cancel` load the React pages. Those pages read `order_id` and then ask the API for the stored status.

## Sandbox test

1. Set the sandbox variables and restart the API.
2. Sign in as a public donor whose display name has a first and last name, or type both on the donation form.
3. Enter an amount, `LKR` or `USD`, and a billing address. Choose Pay by card.
4. On the PayHere sandbox page, use a sandbox test card from PayHere’s current testing guide. Do not type that card into DRRAS.
5. After the redirect, confirm the DRRAS page shows the status returned by `GET /api/v1/donation-payments/card/{orderId}`.
6. Confirm the payment row is `SUCCESS`, the donation is `VERIFIED`, and one receipt arrived. A second notification must not send a second receipt.
7. Repeat with a declined sandbox card and confirm the donation stays unreceived and no success receipt is sent.
8. Record a cash payment as an administrator and confirm an officer can still verify it.

Automated tests cover the hash, the checksum, rejected notifications, status changes, duplicate callbacks, and cash payments. They do not call PayHere.

## Security

- The merchant secret is read from the environment and is not part of any JSON response.
- The notify URL is the only payment route opened to anonymous callers.
- Invalid notifications do not change rows.
- Card checkout payments cannot be edited through the manual payment API.
- Email failure does not roll back a captured payment.

## Known limits

- Sandbox and live credentials are different. A sandbox secret will not validate a live notification.
- Address, city, and country are collected for PayHere only. They are not donor profile fields.
- There is no self-service page that changes a one-word account name. The checkout form asks for a first and last name in that case.
- A chargeback sets the donation to `REJECTED` so it is not shown as received funds. It does not move inventory, because a card donation has no stock.
- This has not been proven against the live PayHere gateway. Leave `PAYHERE_SANDBOX=true` and `PAYHERE_LIVE_ENABLED=false` until a sandbox payment, including the notification, has succeeded on an approved HTTPS host.
