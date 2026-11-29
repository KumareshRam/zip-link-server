# Repository Instructions

## Documentation

- Add or update Javadocs for every new or modified Java type.
- Document public and protected constructors and methods, including parameters, return values, and exceptions where relevant.
- Keep documentation accurate when behavior or a public API changes. Avoid comments that only restate the code.

## Tests

- Add or update JUnit 5 tests for every behavior change.
- Cover the normal flow, relevant validation and error cases, and edge cases introduced or affected by the change.
- Mock external dependencies in unit tests; add integration tests when persistence or Spring configuration behavior changes.
- Run the relevant tests with Maven before finishing, and report the command and result. For broader changes, run `./mvnw verify` to refresh the JaCoCo report.

## Application Design

- Keep layers clear: controllers handle HTTP, services contain business logic, and repositories handle MySQL access. Do not expose JPA entities directly from API responses.

## Configuration and Logging

- Keep credentials and environment-specific values out of source control; read them from environment variables or local configuration that is not committed.
- Add logs at meaningful operational boundaries and failure paths. Use the existing SLF4J logger, include useful context, and never log credentials, tokens, or full destination URLs.
- Avoid duplicate or routine success logs that add noise without helping diagnose behavior.

## Test Quality

- Test observable behavior rather than writing tests only to increase line coverage. Include success, validation, failure, and relevant edge cases for changed behavior.
