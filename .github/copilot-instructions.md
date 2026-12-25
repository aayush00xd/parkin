# Smart Parking Workspace Instructions

- This project follows a modular monolith architecture.
- Backend code belongs under `backend/src/main/java/com/parkingmanagement` by feature package.
- Use DTOs and MapStruct; do not expose JPA entities through REST APIs.
- Use Java `BigDecimal` for money and never use `double` or `float` for financial values.
- Database changes must be Flyway migrations under `backend/src/main/resources/db/migration`.
- Keep credentials in environment variables and `.env`, never in source control.
- Complete and verify each implementation phase before proceeding to the next phase.
