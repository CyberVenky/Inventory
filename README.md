# Inventory Management System

This repository contains a Spring Boot backend and an Angular frontend for an inventory management system with billing.

## Development

- Backend: `mvn spring-boot:run` (or `./mvnw spring-boot:run` if you have the Maven wrapper)
- Frontend: `cd inventory-frontend && npm start`

## Running Tests

 
 Simple local helpers
 
 - Windows PowerShell: `.\scripts\run-tests.ps1` — runs `mvn test` if Maven is installed, otherwise uses Docker (maven image) as a fallback.
 - POSIX (macOS / Linux): `./scripts/run-tests.sh` — same behavior as above.
 

CI is configured via `.github/workflows/ci.yml` to run backend tests on push and pull requests.

If you'd like me to push these changes and open a PR so CI runs automatically, run the following in your repo root to initialize a branch:

PowerShell:
	.\scripts\init-and-branch.ps1

POSIX:
	./scripts/init-and-branch.sh

Then add your remote and push:

	git remote add origin <your-repo-url>
	git push -u origin feat/product-import-tests

After pushing, create a PR on GitHub (title suggestion: "feat: product import UI + backend import + tests").

CI note: the repository contains a workflow `.github/workflows/run-stack-and-tests.yml` which will run backend unit & integration tests and perform a basic smoke check against the packaged backend. For that workflow to run correctly you must define the following secret in your GitHub repository settings:

- `MSSQL_SA_PASSWORD` — the SA password for SQL Server used by the workflow (must satisfy SQL Server complexity rules).

If you'd like, after you push the branch I can monitor the PR and fix any failing tests or issues found in CI.
