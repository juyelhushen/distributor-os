# DistributorOS engineering instructions

- Preserve the Java 25, Spring Boot 4, Maven, PostgreSQL and modular-monolith architecture.
- Apply SOLID and Clean Code pragmatically. Use meaningful domain names and small, cohesive classes and methods.
- Prefer constructor injection, explicit transaction boundaries and centralized exception handling.
- Use DTOs at API boundaries rather than exposing JPA entities. Keep business logic out of controllers.
- Use parameterized queries; never concatenate untrusted input into SQL.
- Keep secrets out of Git and supply sensitive configuration via environment variables or a secret manager.
- Avoid unnecessary static utility classes and design patterns; use a pattern only when it solves a real problem.
- Add positive, negative, validation and edge-case tests appropriate to the change.
- Maintain the quality gates and follow CONTRIBUTING.md; never suppress findings globally or exclude business logic to inflate coverage.
