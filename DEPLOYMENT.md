# Deployment

This is a single-container Spring Boot application. Deploy it as a Docker web service; the backend serves the frontend from `/` and all browser API calls are same-origin.

## Render free tier

The included `render.yaml` can be deployed with Render **New -> Blueprint**. It builds `backend/Dockerfile`, uses the platform `PORT`, and checks `/` for health.

The default database is file-backed H2, so the service starts without a separate database. Free container storage may be reset on redeploys or restarts. For durable data, provide these environment variables in the service settings:

```text
SPRING_DATASOURCE_URL=jdbc:mysql://HOST:3306/DATABASE?useSSL=true&serverTimezone=UTC&allowPublicKeyRetrieval=true
SPRING_DATASOURCE_USERNAME=...
SPRING_DATASOURCE_PASSWORD=...
SPRING_DATASOURCE_DRIVER=com.mysql.cj.jdbc.Driver
```

## Local

From `backend`, run `./mvnw spring-boot:run` and open `http://localhost:8080`. H2 is used by default.
