# Backend Java

Spring Boot REST API for UATS-007.

## Technologies

| Technology | Version | Purpose |
| --- | --- | --- |
| Java | 21 | Application language and runtime |
| Spring Boot | 4.0.10 | REST API framework with Spring Web MVC |
| Maven | 3.10.2 | Build and dependency management |
| Springdoc OpenAPI | 3.0.3 | Generates the OpenAPI specification |
| Swagger UI | 5.32.2 | Interactive API documentation and testing |
| Spring Data JPA | Managed by Spring Boot | Stores users in the database |
| PostgreSQL | 16 | Database |
| Google API Client | 2.7.0 | Verifies Google ID tokens |
| Spotless | 3.11.0 | Java formatting and style checks |

## Prerequisites

| Required tool | Version | Purpose | Installation |
| --- | --- | --- | --- |
| Git | Current stable release recommended | Clone the repository and work with branches | [Git downloads](https://git-scm.com/downloads) |
| JDK | 21 | Compile, test and run the application | [Eclipse Temurin 21](https://adoptium.net/temurin/releases/?version=21) |
| PostgreSQL | 16 | Store users. Run it with Docker or install it locally | [Docker](https://docs.docker.com/get-started/get-docker/) or [PostgreSQL downloads](https://www.postgresql.org/download/) |

You also need a Google OAuth Client ID. Ask the team for the shared one.

Choose the full JDK for your operating system and processor. The first build
needs internet access. The Maven Wrapper downloads Maven, and Maven resolves
the libraries and plugins declared in [pom.xml](pom.xml), including Spring Web
MVC, springdoc OpenAPI, test dependencies and Spotless.

The health endpoint alone needs no database. For branches with database
integration, use the shared Neon development branch and a separate database
for tests. See [PostgreSQL setup](docs/local-development.md#postgresql-setup).
GitHub Actions starts a fresh PostgreSQL 18 service for each pull request job.

**Changing the database schema?** Read the [Flyway and Neon guide](docs/database-migrations.md)
before starting the backend with a pending migration. Spring Boot can apply
it to everyone’s shared database on startup.

## Quick start

Clone the integration branch, then run the commands from the repository root.

```sh
git clone --branch development https://github.com/UATS-007/backend-java.git
cd backend-java
java -version
javac -version
```

Both Java commands should report version 21.

Before the first build, complete
[Configure the database and Google sign-in](docs/local-development.md#configure-the-database-and-google-sign-in).
Without these steps the API does not start and two tests fail.

Check the Java version used by
the wrapper, build and test the project, then start the API.

**Windows (PowerShell)**

```powershell
.\mvnw.cmd --version
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

**Linux and macOS**

```sh
./mvnw --version
./mvnw clean verify
./mvnw spring-boot:run
```

## API

Open [GET /health](http://localhost:8080/health). A running server returns
HTTP 200 with the following JSON.

```json
{"message":"ok"}
```

- [Swagger UI](http://localhost:8080/swagger-ui/index.html)
- [OpenAPI JSON](http://localhost:8080/v3/api-docs)

The default port is 8080. Set `PORT` to override it. Press Ctrl+C in the
terminal to stop the server.

### Google sign-in

The frontend gets an ID token from Google and sends it to the API:

```json
{"idToken":"<Google ID token>"}
```

| Request | Purpose | Success |
| --- | --- | --- |
| `POST /auth/google/sign-up` | Register a new user | 201 |
| `POST /auth/google/sign-in` | Sign in an existing user | 200 |
| `GET /users/me?sub=...` | Get profile and settings | 200 |
| `PATCH /users/me?sub=...` | Update only the settings that are sent | 200 |

Users are identified by `sub`, the permanent Google account ID, not by email.
If a user's verified Google email changes, it is updated at the next sign-in.
Signing in does not create a user.

| Error | Meaning |
| --- | --- |
| 400 | `idToken` is missing |
| 401 | Google token is invalid |
| 403 | Google email is not verified (sign-up only) |
| 404 | User is not registered |
| 409 | User is already registered |

> **Temporary:** `/users/me` takes `sub` as a query parameter and does not check
> who sends the request. This must be replaced with JWT before production.

## Testing and formatting

The tests need the same database and `GOOGLE_CLIENT_ID` as the API.

| Task | Windows PowerShell | Linux / macOS |
| --- | --- | --- |
| Run tests | `.\mvnw.cmd test` | `./mvnw test` |
| Check formatting | `.\mvnw.cmd spotless:check` | `./mvnw spotless:check` |
| Apply formatting | `.\mvnw.cmd spotless:apply` | `./mvnw spotless:apply` |
| Build, test and check formatting | `.\mvnw.cmd clean verify` | `./mvnw clean verify` |

## Contributing

If you change dependencies, tools or local setup, see
[Maintaining development documentation](CONTRIBUTING.md).
