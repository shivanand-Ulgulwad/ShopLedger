# ShopLedger

A multi-tenant retail billing and inventory management REST API built with Java 21 and Spring Boot 3.5.

## Stack
- Java 21, Spring Boot 3.5.7, Maven
- Spring Web, Spring Data JPA, Bean Validation
- MySQL 8 and Flyway
- Lombok, Springdoc OpenAPI
- JUnit 5 and H2 for tests

## Run locally
1. Install Java 21, Maven and MySQL 8.
2. Configure `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` (or edit `application.yml`).
3. Run `mvn spring-boot:run`.
4. Swagger UI: `http://localhost:8080/swagger-ui.html`.

## Tests
Run `mvn clean test`.

The package directories represent the planned application modules. Empty directories are placeholders, not implemented features. Build each module incrementally and test it before moving to the next phase.
