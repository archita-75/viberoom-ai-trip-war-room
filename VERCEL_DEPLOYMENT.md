# Vercel deployment

The repository's static frontend is in `Frontend/`.

## Frontend

Configure a Vercel project with:

- Framework Preset: **Other**
- Root Directory: `Frontend`
- Build Command: leave empty
- Output Directory: `.`

Set the `API_BASE_URL` environment variable to the public HTTPS URL of the hosted Spring Boot backend, including `/api` (for example, `https://your-backend.example.com/api`).

The frontend reads `window.VIBEROOM_API_BASE` and falls back to `VITE_API_BASE_URL` when available, otherwise it uses `/api` in production or `http://localhost:8080/api` for local development.

## Backend

Vercel does not run the Spring Boot application in this repository as a serverless Java service. Deploy `backend/` separately to a Java-capable host and provision MySQL. Set these backend environment variables:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `FRONTEND_URL` (your Vercel origin)

After deploying the backend, set `API_BASE_URL` in Vercel and redeploy the frontend.
