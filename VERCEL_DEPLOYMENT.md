# Vercel Drop deployment

The static site lives in `Frontend/`. Upload that directory (or its contents, if the upload flow asks for the site root) to Vercel Drop. The site uses plain HTML, CSS, and JavaScript, so it has no build command or generated build directory. The root `vercel.json` also configures Vercel's static output directory as `Frontend` when deploying this repository as a Vercel project.

## What the static deployment includes

Vercel serves `index.html` and `app.js`; this does not deploy or run the Java backend or MySQL. The frontend is currently hard-coded to call `http://localhost:8080/api`. In a visitor's browser, `localhost` refers to that visitor's own device, so API-backed login, trip planning, itinerary, expense, and chat features will not work on the deployed site as-is.

To connect the UI to a backend later, update the API base in `Frontend/app.js` to the backend's public HTTPS URL ending in `/api`, and replace the localhost URLs in the downvote and unlock handlers with `API_BASE`-based URLs. The backend URL is public configuration, not a secret. Never put database credentials, API keys, or other secrets in frontend files.

## Backend prerequisites (only for interactive features)

Before deploying a backend, verify that it implements the endpoints called by `Frontend/app.js`. The current repository tree contains only `BackendApplication.java` under the Java package, plus the minimal `application.properties`; it does not contain the API controllers or CORS/security configuration described in the README. Do not expect the interactive application to work until those endpoints and the required backend configuration exist.

If a working backend is available or implemented, host the Spring Boot service and a persistent MySQL database separately from Vercel, on infrastructure that supports Java or Docker. Configure datasource URL, username, and password as backend-only environment variables using credentials created for production; do not reuse the local Docker Compose root credentials. Configure the service to listen on the port assigned by its host. Configure backend CORS to allow only the production Vercel origin and any explicitly needed preview origins; do not use an unrestricted production wildcard.

## Smoke test

After the static deploy, confirm that the Vercel URL loads `index.html` and `app.js`. API interactions require the separately hosted, verified backend and will otherwise fail; check browser developer tools' Network and Console panels when connecting it.
