# Inventory Management System — Backend (Spring Boot)

This project implements the backend REST API for an Inventory Management System with billing. It includes core scaffolding for JWT-based authentication, user/role entities and basic security config.

Quick start

- Configure SQL Server connection in `src/main/resources/application.yml`
- Build and run: `mvn spring-boot:run`

Notes

- This is a starting scaffold. Next steps: add Product/Supplier/Invoice entities, services, controllers, unit tests, migration scripts (Flyway), and production configuration.

Security

- JWT secret is in `application.yml` for dev; use environment variables or secret manager in production.

Contact

- Generated scaffold by GitHub Copilot (Raptor mini).