# Vercel Drop deployment

The static frontend is in `Frontend/`. Upload that directory (or its contents, if Vercel Drop asks for the site root). It is plain HTML, CSS, and JavaScript and requires no build command. `vercel.json` configures the same output directory for a Vercel project import.

## Frontend API configuration

The frontend needs the public HTTPS URL of a deployed API, ending in `/api`. No backend URL was supplied for this change, so `Frontend/api-config.js` contains a clearly marked example value that must be replaced with the real public URL before connecting API requests. This URL is public configuration; never put credentials or secrets in frontend files.

The API configuration must be loaded before `app.js`. The existing `Frontend/app.js` currently hard-codes `http://localhost:8080/api` and has additional localhost URLs in the downvote and unlock handlers. Until those references are changed to use the configured API base, setting the URL in `api-config.js` alone will not connect the application. Static deployment can still publish the UI, but API-backed features will not work for visitors without the code change and a reachable API.

## Backend status and hosting

Vercel Drop only hosts the static frontend. A working Spring Boot API and persistent MySQL database need separate hosting. The repository source inspected for this deployment contains `BackendApplication.java` but no API controllers or existing CORS/security configuration, despite the feature descriptions in the README. Verify or implement the API routes before expecting authentication or trip features to work.

When a working backend exists, deploy it on Java/Docker-capable hosting and provision a persistent MySQL database. Configure these backend-only environment variables:

- `SPRING_DATASOURCE_URL` — JDBC URL for the production database.
- `SPRING_DATASOURCE_USERNAME` — production database user.
- `SPRING_DATASOURCE_PASSWORD` — production database password.
- `APP_CORS_ALLOWED_ORIGINS` — comma-separated exact browser origins, such as `https://your-project.vercel.app` and explicitly selected preview origins.
- `PORT` — assigned by the hosting platform; the app defaults to `8080` locally.

Use a least-privilege database user and do not reuse the local Docker Compose root credentials in production. CORS should allow only explicitly configured origins, not an unrestricted wildcard.

## Smoke test

After deploying the static site, verify the page and scripts load. Once a verified backend exists and the real public API URL is configured in the frontend code, test authentication and trip operations and inspect browser Network/Console errors. Confirm that the backend can reach its database and accepts the exact Vercel origin.
