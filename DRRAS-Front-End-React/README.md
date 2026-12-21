# DRRAS frontend

React, TypeScript, and Vite. The development server proxies `/api` to `http://127.0.0.1:8080` and does not forward the page origin, so the same API can serve this site and the Docker site at http://127.0.0.1:4173. Start the backend first, then:

```bash
npm install
npm run dev
```

The development site is http://localhost:5173. Sign in with a development account from the backend `.env`. Do not use those accounts in production.

The sign-in page links to `/forgot-password`. `/reset-password` opens from the email link and does not require a session. Both routes stay public. A reset request checks that the address looks like an email; the API shows `This email is not registered` for unknown addresses and a confirmation after a registered address is accepted. The reset form checks the password rule and that the two passwords match before it calls the API. SMTP setup and the reset workflow are in [the backend document](../DRRAS-Back-End/docs/BACKEND.md).

A public account pays by card from `/donations`. The browser posts the checkout form to PayHere. Card number, expiry, and security code are not fields on this site. `/donations/payment/return` and `/donations/payment/cancel` load the payment status from the API. PayHere setup is in [the PayHere document](../DRRAS-Back-End/docs/PAYHERE.md). Do not put the merchant secret in `VITE_` variables.

Public visitors can read alerts, disasters, shelters, and donations, and can register a victim request with device GPS or a map click. Officers and administrators use the map, operations, resources, aid, and decision-support screens. The screens are `/dashboard`, `/victim-requests`, `/map`, `/operations`, `/resources`, `/donations`, and `/decision-support`.

The assistant and the allocation screen explain recorded data. They do not register a victim, reserve stock, change inventory, approve aid, or start a rescue. A person confirms those steps on the other screens.

For a production build, set the API origin and build:

```bash
VITE_API_BASE_URL=https://api.example.com npm run build
```

Serve `dist` as a static site. The API `CORS_ALLOWED_ORIGINS` value must be that site's origin. The current local production build uses `http://127.0.0.1:8080` and is served at http://127.0.0.1:4173. Deployment and backup are in [the backend production document](../DRRAS-Back-End/docs/PRODUCTION.md).

On Vercel, set `VITE_API_BASE_URL` to the public HTTPS backend origin before the production build. Vite writes that value into the JavaScript bundle. If it is missing, the browser requests `/api/v1` from the Vercel domain, the SPA rewrite returns `index.html`, and dashboard widgets receive a non-JSON response. Do not put a temporary tunnel URL in source control. After changing the variable, redeploy so the new build includes it. The backend CORS list must include `https://drras-frontend.vercel.app` and `https://drras.akilaabeysekara.com`. Password-reset emails open `/reset-password?token=...` on that frontend origin.

## Tests

```bash
npm test
npm run build
```

`npm test` checks the password policy, forgot-password email checks, reset-password form checks, the victim-location payload, map place and address text, API error text, and the PayHere checkout field list. `npm run build` typechecks the application and writes `dist`.
