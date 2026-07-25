# AGENTS.md

Monorepo sub project ./api

Essential rules for working in this Quarkus project.

Detailed guidance for specific tasks is available in .agents/skills/ — consult the relevant skill when performing that type of work.

## Project Overview

Library API that serves data from multiple endpoints such as gRPC, GraphQL, REST and MCP.

The dataset is ingested from HuggingFace via JobRunr and DuckDB.

Postgres is used for storing the dataset.

Flyway is used for database migrations.

Mise is used as a task runner for development and deployment scripts.

Mise is being used a monorepo.

## Project structure

- Maven standalone project structure.
- Code Formatting via Spotless see mise task `mise run format`

### What is inside src/main

The megalinter config is located in the root of the monorepo see `.mega-linter.yml`

- checkstyle - Google java checkstyle for megalinter
- docker - Dockerfiles for building and running the application
- java - java source code
- pmd - PMD ruleset for megalinter
- proto - Protocol Buffers files for gRPC services
- resources - application resources such as database migrations (Flyway) and Quarkus properties
- spotbugs - SpotBugs exclude rules for megalinter
- sqlfluff - SQLFluff lint rules for megalinter

### Java source code architecture

- The project follows screaming architecture, see `src/main/java/com/github/mangila/library/author` for domain structure.
- Always write unit and integration tests Quarkus style.
- Write clean code and follow best practices.

#### O11y

The Observability stack is OpenTelemetry with Micrometer for OTEL Collector.

Always add o11y metrics for critical service paths and use the `io.micrometer.observation.annotation.Observed;` annotation.

Example annotation:

```java
@Observed(
        name = "account_login",
        lowCardinalityKeyValues = {"service", "login"})
```

### Commands

- Format code with `mise //api:format`
- Run code analysis with `mise //:megalinter`
- Run tests with `mise //api:test`
- Run markdown spellcheck with `mise //:vale`

### Skills

- ensure4j - Defensive pre- / post-conditions programming for Java
