# Hide n Seek backend

## Local setup

Start PostgreSQL with `docker compose up -d`, then set a JWT secret and run `./mvnw spring-boot:run`.

```powershell
$env:DB_PASSWORD="postgres"
$env:JWT_SECRET="replace-with-a-unique-secret-at-least-32-characters"
.\mvnw.cmd spring-boot:run
```

Flyway applies all database migrations at startup. Import `postman/Hide-n-Seek.postman_collection.json` and `postman/Local.postman_environment.json` into Postman for the lobby acceptance flow.
