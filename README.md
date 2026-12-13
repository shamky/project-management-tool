# Project Management Tool
Java 21 / Spring Boot 3.5 / MySQL 8.4 REST backend. Source delivery; build and runtime verification pending.

## Run with Docker Desktop
1. Install Docker Desktop with Linux containers enabled. Open PowerShell in this folder.
2. Copy `.env.example` to `.env` using `Copy-Item .env.example .env`.
3. Fill both database passwords with distinct strong values. Generate a JWT key in PowerShell:
   `$bytes = New-Object byte[] 32; [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes); [Convert]::ToBase64String($bytes)`
   Paste the output into JWT_SECRET in .env. Never commit .env.
4. Run `docker compose up --build -d` and `docker compose logs -f app`.
5. Open http://localhost:8080/api/v1/health and http://localhost:8080/swagger-ui/index.html.
6. Stop using `docker compose down`. Adding `-v` permanently deletes the database volume.

## Run locally
Install JDK 21, Maven 3.9+, MySQL 8.4. Create a fresh database `project_manager_v2` and grant a dedicated user schema privileges (Flyway needs DDL). Set DB_URL, DB_USER, DB_PASSWORD and JWT_SECRET as environment variables. Run `mvn spring-boot:run`. Flyway creates tables; Hibernate validates the schema. Do not point at the old project database.

## Test
`mvn test` runs unit tests and MySQL integration tests (integration tests skip if Docker is unavailable). Import `postman/collection.json`. Run requests in order on a fresh database; change emails before repeating. Swagger supports Bearer authorization.

## Design
Controllers -> services -> repositories -> Hibernate -> MySQL. Spring Security validates signed JWTs; services enforce project roles. DTO records isolate persistence entities. Explicit association entities support membership roles and multiple task assignees. Flyway migrations provide reproducible schema. All project mutations acquire a project row lock inside a transaction to serialize membership and assignment changes. Database cascades remove dependent records on hard deletion. The project owner cannot be removed or demoted. Outsiders receive 404; members lacking permissions receive 403. Tokens expire after 15 minutes; no refresh tokens. Deadlines use UTC calendar dates. Assignment addition is idempotent and atomic. All assignees share task status.

For learning, the Java classes share one package with package-private entity fields; controllers, services and repositories remain separate classes. This is a simplification of the proposed package hierarchy. Future refactoring can split packages and encapsulate entities. Task listing currently performs per-task assignment queries; optimize with batch fetching after measuring. Production deployment requires HTTPS, rate limiting, secret rotation and further security testing. No frontend is included.

## Verification status
Java 21 is available in the generation environment, but Maven, Docker and dependency network access are unavailable. Compilation, tests and runtime have not been verified. The included tests are starting coverage, not a comprehensive security audit. Dependency versions are pinned choices, not verified latest releases.
