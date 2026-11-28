# Vercel Drop static deployment

The static frontend is in `Frontend/`. Upload that directory (or its contents, if Vercel Drop asks for the site root). It is plain HTML, CSS, and JavaScript and requires no build command. `vercel.json` configures the same output directory for a Vercel project import.

## Frontend API configuration

`Frontend/api-config.js` is the public runtime configuration point. Set `window.VIBEROOM_API_BASE` to the public backend URL ending in `/api`, for example `https://api.example.com/api`. This value is public and must not contain credentials or secrets. Include `api-config.js` before `app.js` in `Frontend/index.html`:

```html
<script src="api-config.js"></script>
<script src="app.js"></script>
```

The repository currently has no deployed backend URL, so replace the example URL when one is available. The static site can be deployed without an API, but the login and trip features require a reachable backend. The existing frontend source still contains localhost API URLs; until it is updated to use the configured base consistently, configuring this variable alone will not connect all frontend requests.

## Backend status and hosting

The current source tree has `BackendApplication.java` but no API controllers or CORS/security configuration. The README describes features whose endpoints are not present in the inspected tree. Verify or implement the API before expecting the interactive app to work. Vercel Drop only hosts the static frontend; a working Spring Boot API and persistent MySQL database need separate hosting.

When a working backend exists, deploy it on Java/Docker-capable hosting and provision a persistent MySQL database. Configure these backend-only environment variables:

- `SPRING_DATASOURCE_URL` — JDBC URL for the production database.
- `SPRING_DATASOURCE_USERNAME` — production database user.
- `SPRING_DATASOURCE_PASSWORD` — production database password.
- `APP_CORS_ALLOWED_ORIGINS` — comma-separated exact browser origins allowed to call the API, such as `https://your-project.vercel.app` and explicitly selected preview origins.
- `PORT` — supplied by the backend host; defaults to `8080` if absent.

Use a least-privilege database user and never reuse the local Docker Compose root credentials in production. Do not put database credentials or API keys in frontend code. CORS configuration uses explicit origins, not an unrestricted wildcard.

## Smoke test

After deploying the static site, verify the page and scripts load. Then, only after the backend endpoints are available and the public API URL is configured, test authentication and trip operations and inspect browser Network/Console errors. Confirm the backend can reach its database and accepts the exact Vercel origin.
