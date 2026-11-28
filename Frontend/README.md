# Frontend deployment notes

`Frontend/` is a static HTML/JavaScript site and can be uploaded directly to Vercel Drop without a build step. See the repository's [`VERCEL_DEPLOYMENT.md`](../VERCEL_DEPLOYMENT.md) for deployment steps, the current API limitation, and backend prerequisites.

The JavaScript currently targets `http://localhost:8080/api`. That address is local to each visitor, not a hosted API. Static deployment publishes the UI only; authentication and trip features require a verified public backend. Do not put backend credentials or other secrets in this directory.
