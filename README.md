# Ledger

An open-source double-entry ledger service.

## Status

In development. The project skeleton and the health endpoint are in place; no business features are implemented yet.

## Architecture

Ledger is a modular monolith: it is built, deployed and run as a single application. Inside it, the code is divided into packages by business area rather than by technical layer.

| Package | Responsibility |
| --- | --- |
| `account` | Accounts and their basic information |
| `ledger` | Money movements as double-entry ledger entries |
| `transfer` | Requests to transfer money between accounts |
| `common` | Small shared types without business rules |
| `config` | Spring and framework configuration |

Architecture decisions are recorded in [docs/adr](docs/adr).

## Requirements

- JDK 21

Maven does not need to be installed; the Maven Wrapper downloads it.

## Getting started

```bash
git clone https://github.com/mustafaemreucakli/ledger.git
cd ledger
./mvnw spring-boot:run
```

In another terminal, check that the application is up:

```bash
curl -i http://localhost:8080/actuator/health
```

The response should be `200` with `"status":"UP"`.

Build the project and run all tests:

```bash
./mvnw verify
```

## Technology

In use: Java 21, Spring Boot 4.2.1, Maven.

The libraries below are planned and not added yet. Their compatibility with Spring Boot 4.2.1 was checked in advance:

| Library | Version | Source of the check | Checked on |
| --- | --- | --- | --- |
| Flyway | 12.11.0 | Managed by the Spring Boot 4.2.1 BOM | 2026-12-23 |
| Testcontainers | 2.0.5 | Managed by the Spring Boot 4.2.1 BOM | 2026-12-23 |
| Spring for Apache Kafka | 4.2.1 | Managed by the Spring Boot 4.2.1 BOM | 2026-12-23 |
| springdoc-openapi | 3.3.0 | [springdoc compatibility matrix](https://springdoc.org/#what-is-the-compatibility-matrix-of-springdoc-openapi-with-spring-boot) (not managed by Spring Boot) | 2026-12-23 |

## License

Licensed under the [Apache License 2.0](LICENSE).
