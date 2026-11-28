# Deploy the frontend to Vercel

This repository includes a static HTML/JavaScript frontend in `Frontend/`. Vercel can serve these files directly; no build step, Spring Boot runtime, or MySQL database is needed just to host the website.

## Vercel setup

1. Import this repository into Vercel and keep the project root at the repository root (`.`).
2. Select **Other** as the framework preset.
3. Set the build command to **None** (or leave it blank).
4. Set the output directory to `Frontend` (also configured in `vercel.json`).
5. Deploy. The site entry point is `Frontend/index.html`.

## API-backed features

Static deployment hosts the frontend only. The JavaScript calls backend endpoints for login and registration, trips, itinerary, expenses, and chat. The current API base is hard-coded as `http://localhost:8080/api`; in a visitor's browser, `localhost` refers to that visitor's own computer. As a result, the page can be served by Vercel, but those API-backed interactions will not work for visitors with the current configuration.

No backend or database deployment is required to publish the static files. To make the interactive features work, first verify that the backend implements the endpoints the frontend calls, deploy a working API and its required data store separately, and update the frontend API base to that publicly reachable HTTPS service. A Vercel environment variable alone will not change the current hard-coded frontend URL.
