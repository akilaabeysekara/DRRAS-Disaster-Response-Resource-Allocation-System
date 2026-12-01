# DRRAS frontend

The Vite development server proxies `/api` to `http://localhost:8080`. Start the backend first, then:

```bash
npm install
npm run dev
```

Sign in with a development account. Public visitors can read alerts, disasters, shelters, and donations, and can register a victim request with device GPS or a map click. Officers and administrators use the map, operations, resources, aid, and decision-support screens.

For a production build, set the API origin and build:

```bash
VITE_API_BASE_URL=https://api.example.com npm run build
```

`npm test` checks the password policy, victim-location payload, and API error text. The assistant and allocation screens stay advisory: they do not submit operational changes.
