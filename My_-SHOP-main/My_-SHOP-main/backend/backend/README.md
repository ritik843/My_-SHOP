# School Uniform Inventory and Billing App

Spring Boot MVC application for school uniform inventory management and employee billing.

## Tech Stack
- Java 21
- Spring Boot
- Spring MVC + Thymeleaf
- Spring Data JPA / Hibernate
- H2 in-memory database
- Bootstrap + simple JavaScript

## Default Users
- `admin` / `admin` (ADMIN)
- `emp` / `emp` (EMPLOYEE)

## Features
- Role-based login and redirect
- Admin dashboard with:
  - School CRUD
  - Item CRUD
  - Size and price CRUD
  - Stock upsert by school + item + size
  - Bill and stock reports with low-stock highlight
- Employee billing page with dynamic dropdowns
- Transactional bill generation with stock validation and stock reduction
- Printable receipt page

## Run Instructions
1. Open terminal in `backend/backend`.
2. Build and run:
   ```powershell
   .\mvnw spring-boot:run
   ```
3. Open app:
   - Main app: `http://localhost:8080/login`
   - H2 Console: `http://localhost:8080/h2-console`
4. H2 console settings:
   - JDBC URL: `jdbc:h2:mem:schooldb`
   - User: `sa`
   - Password: *(leave blank)*

## Notes
- Sample schools/items/sizes/stock are seeded automatically at startup.
- Database is in-memory and resets each time the app restarts.
