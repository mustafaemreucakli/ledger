# Ledger

[![CI](https://github.com/mustafaemreucakli/ledger/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/mustafaemreucakli/ledger/actions/workflows/ci.yml)

An open-source double-entry ledger service.

## Status

In development. The project skeleton, the health endpoint, the PostgreSQL setup and the CI workflow are in place; no business features are implemented yet.

## Architecture

Ledger is a modular monolith: it is built, deployed and run as a single application. Inside it, the code is divided into packages by business area rather than by technical layer.

| Package | Responsibility |
| --- | --- |
| `account` | Accounts and their basic information |
| `ledger` | Money movements as double-entry ledger entries |
| `transfer` | Requests to transfer money between accounts |
| `common` | Small shared value types, such as money, that check only their own validity |
| `config` | Spring and framework configuration |

Architecture decisions are recorded in [docs/adr](docs/adr). The domain terms and the ER diagram are in [docs/domain.md](docs/domain.md).

## Requirements

- JDK 21
- Docker with Docker Compose (both are included in Docker Desktop)

Maven and PostgreSQL do not need to be installed: the Maven Wrapper downloads Maven, and PostgreSQL runs in Docker.

## Getting started

```bash
git clone https://github.com/mustafaemreucakli/ledger.git
cd ledger
cp .env.example .env
```

Set `POSTGRES_PASSWORD` in `.env`. The file is ignored by Git and must not be committed.

Start PostgreSQL, then run the application with the `local` profile:

```bash
docker compose up -d
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Flyway applies the migrations in `src/main/resources/db/migration` at startup. Without a profile the application does not start, because no database is configured.

In another terminal, check that the application is up:

```bash
curl -i http://localhost:8080/actuator/health
```

The response should be `200` with `"status":"UP"`.

Build the project and run all tests:

```bash
./mvnw verify
```

The tests need only a running Docker, not `.env` or `docker compose up`. They start their own temporary PostgreSQL with Testcontainers, using the image version from `compose.yaml`.

## Technology

In use: Java 21, Spring Boot 4.2.1, Maven, PostgreSQL 18, Flyway, Testcontainers. Flyway and Testcontainers versions are managed by the Spring Boot BOM.

The libraries below are planned and not added yet. Their compatibility with Spring Boot 4.2.1 was checked in advance:

| Library | Version | Source of the check | Checked on |
| --- | --- | --- | --- |
| Spring for Apache Kafka | 4.2.1 | Managed by the Spring Boot 4.2.1 BOM | 2026-12-23 |
| springdoc-openapi | 3.3.0 | [springdoc compatibility matrix](https://springdoc.org/#what-is-the-compatibility-matrix-of-springdoc-openapi-with-spring-boot) (not managed by Spring Boot) | 2026-12-23 |

## License

Licensed under the [Apache License 2.0](LICENSE).
