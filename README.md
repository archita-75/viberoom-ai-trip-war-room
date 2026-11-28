# ✨ VibeRoom — Collaborative AI Trip War Room

**VibeRoom** is a collaborative trip-planning web application. The repository contains a static HTML/JavaScript frontend in `Frontend/` and a Spring Boot backend scaffold in `backend/`.

## Deployment

### Static frontend on Vercel Drop

Upload `Frontend/` (or its contents if prompted for the site root) to Vercel Drop. The frontend is plain HTML/CSS/JavaScript and has no build step. For a Vercel project import, keep the repository root as the project root and use the `Frontend` output directory configured in `vercel.json`.

The UI can be published independently, but the current frontend still points API calls at `http://localhost:8080/api`; that address refers to each visitor's own computer. Replace the API base in `Frontend/app.js` with the deployed backend's public HTTPS `/api` URL, and update the downvote and unlock calls to use the same `API_BASE`. Do not put database passwords or other secrets in frontend code. `Frontend/api-config.js` is an example placeholder only and is not currently loaded by `index.html` or consumed by `app.js`.

### Backend and database (interactive features only)

The Spring Boot service and persistent MySQL database must be hosted separately from Vercel. The currently inspected Java source tree only contains `BackendApplication.java`; API controller implementations and CORS/security configuration are not present, despite the feature descriptions below. Verify/implement the API before expecting the frontend's authentication and trip features to work.

When a working backend exists, configure these backend environment variables on its hosting provider:

- `SPRING_DATASOURCE_URL` — production JDBC URL.
- `SPRING_DATASOURCE_USERNAME` — production database user.
- `SPRING_DATASOURCE_PASSWORD` — production database password.
- `APP_CORS_ALLOWED_ORIGINS` — exact Vercel production origin and any explicitly permitted preview origins.
- `PORT` — host-assigned listening port (defaults to `8080` for local runs).

Use production credentials with least privilege; do not use the local Docker Compose `root` credentials. Never commit secrets. CORS must use explicit origins rather than an unrestricted wildcard.

See [`VERCEL_DEPLOYMENT.md`](VERCEL_DEPLOYMENT.md) for deployment details and the current API limitations.

## Tech stack and intended features

- **Backend:** Java, Spring Boot, Spring Data JPA, Spring Security, REST APIs, Maven
- **Database:** MySQL
- **Frontend:** HTML5, Tailwind CSS, vanilla JavaScript
- **DevOps:** Docker and Docker Compose for local development

The UI describes authentication, shared trip rooms, itinerary voting, expense tracking, and chat; those flows require API endpoints that are not present in the backend source tree currently checked in.
