Additional Notes

- Default admin: The app seeds roles `ROLE_ADMIN` and `ROLE_STAFF` and a default admin user on first run: **admin / Admin@123**. Change this in `DataInitializer` for production.

API endpoints (examples)

- POST `/api/auth/login` { username, password } -> { token }
- POST `/api/auth/register` -> register staff users (public)
- GET `/api/users` (ADMIN) -> list users
- POST `/api/users` (ADMIN) -> create user (query param `roles` optional)
- PUT `/api/users/{id}/roles` (ADMIN) -> set roles
- PUT `/api/users/change-password` -> change your password

PDF logo

- Place a company logo at `src/main/resources/static/logo.png` (recommended size ~300x100). The PDF generator will automatically include it in generated invoices if the file exists.
