# AGENTS.md

Guidance for the standalone Quarkus Maven project in `api/`. Paths below are relative to this directory unless otherwise stated. Consult the relevant guidance in `.agents/skills/` when working on a supported task.

## Architecture

- Java 25 and Quarkus; `pom.xml` defines dependencies, build plugins, and the Quarkus version.
- The API exposes Open Library data through REST, GraphQL, gRPC, and MCP. Protocol-specific resources and services live in `rest`, `graphql`, `grpc`, and `mcp` under `src/main/java/com/github/mangila/library/`.
- Protocol services delegate lookups to `application/OpenLibraryService`. It checks the local Caffeine cache (`OpenLibraryCache`), then Redis, then DuckDB; successful lower-level lookups populate the caches.
- `integration/duckdb` manages an in-memory DuckDB connection, loads SQL from `src/main/resources/sql`, and queries the Hugging Face Open Library Parquet dataset directly. `application/Bootstrap` initializes the connection, queries, and Hugging Face token at startup and closes the connection on shutdown.
- `integration/redis` provides the Redis cache. `shared` contains dataset types, JSON and tracing utilities, validation, and exception mapping; `config` contains Hugging Face configuration.
- The gRPC contract is `src/main/proto/openlibrary.proto`. When changing a protocol, keep its contract, adapter, validation, and error handling consistent with the shared lookup behavior.

## Configuration and resources

- Set `HF_TOKEN` (see `README.md`) for the Hugging Face integration; do not commit credentials. DuckDB queries need access to the remote dataset.
- Quarkus configuration is in `src/main/resources/application.properties`, with `application-dev.properties`, `application-test.properties`, and `application-it.properties` for profile-specific settings.
- `compose-devservices.yml` configures Redis and Redis Insight; `redis.conf` supplies the Redis configuration.
- `src/main/docker` contains application Dockerfiles. Checkstyle, PMD, SpotBugs, and SQLFluff configuration is under `src/main`; the MegaLinter configuration is at the monorepo root.
- The Grafana dashboard is `src/main/resources/META-INF/grafana/grafana-dashboard-library-api.json`; update it when relevant observability changes require it.

## Development and testing

- Follow the existing package and coding conventions. Use Quarkus-style unit and integration tests and keep overloaded methods together in step-down order.
- Format Java and the POM from the monorepo root with `mise //api:format` (`mvn spotless:apply` in `api/`). Spotless also checks formatting during Maven validation.
- Run `mise //api:test` from the monorepo root, or `mvn clean verify` in `api/`. The mise task runs formatting first, which modifies files. Maven verification includes the `*IT` integration tests; the existing `ApplicationSmokeIT` checks readiness.
- Tests and startup may require `HF_TOKEN`, network access to Hugging Face, and Redis. Check the active Quarkus profile and local services when troubleshooting.
- Run repository-wide analysis with `mise //:megalinter` from the monorepo root. The root `test/` directory contains additional smoke and performance tests; `docs/` and `k8s/` contain documentation and deployment configuration.

## Observability

- Use `io.quarkus.logging.Log` for useful diagnostic logging; avoid logging secrets.
- Instrument critical service paths with Micrometer `@Observed` using low-cardinality attributes, following existing examples. OpenTelemetry exports logs, metrics, and traces as configured in `application.properties`.

## Skills

- `ensure4j`: defensive Java pre- and postconditions.
