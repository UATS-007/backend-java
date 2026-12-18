
# Backend Java

REST API for the UATS-007 project.

## Technologies

- Java 21
- Spring Boot 4.0.10
- Maven
- Swagger/OpenAPI
- Spotless

## How to run

Make sure JDK 21 is installed.

Run the following command from the project directory:

Windows:
```bash
.\mvnw.cmd spring-boot:run
```

Linux/macOS:
```bash
./mvnw spring-boot:run
```

The server will run on http://localhost:8080.

## API

- Health check: GET /health
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI: http://localhost:8080/v3/api-docs

The health endpoint returns HTTP 200 OK:

```json
{
    "status": "UP"
}
```

## Testing and formatting

```bash
.\mvnw.cmd test
.\mvnw.cmd spotless:apply
.\mvnw.cmd spotless:check
.\mvnw.cmd clean verify
```

For Linux/macOS, use `./mvnw` instead of `.\mvnw.cmd`.
