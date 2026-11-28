# Deploy the frontend to Vercel

This repository includes a static HTML/JavaScript frontend in `Frontend/`. Vercel can host that UI as a static site; it does not need a build step.

## Vercel setup

1. Import this repository into Vercel and keep the project root at the repository root.
2. Select **Other** as the framework preset.
3. Set the build command to **None** (or leave it blank).
4. Set the output directory to `Frontend` (also configured in `vercel.json`).
5. Deploy.

The site entry point is `Frontend/index.html`.

## Important: API-backed features

Static hosting only serves the frontend files. The app's JavaScript still calls API endpoints under `/api` via `http://localhost:8080/api`, including authentication, trip planning, itinerary, expense, and chat operations. `localhost` means the visitor's own computer, not the Vercel deployment. Therefore, the UI can be hosted, but those features will not work for visitors until a publicly reachable API is deployed and the frontend is configured to use its HTTPS URL. The repo's current backend source should be checked for implementations of the API routes before planning that backend deployment; a database or Spring Boot service is not required merely to serve the static frontend.
