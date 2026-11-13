# Week 2 Database Implementation Record

**AI-Assisted Campus Marketplace / AI智能校园生活商城**

This file records what was implemented and actually tested during the Week 2 database foundation step. It does not replace `docs/10_Database_Design.md`.

## Implemented

- Spring Boot MySQL/JPA configuration in `backend/src/main/resources/application.properties`.
- Seven JPA entities matching the seven designed tables.
- Local schema creation via `spring.jpa.hibernate.ddl-auto=update` (the Week 1 design is not a SQL/Flyway script).
- Credentials are read from `MYSQL_URL`, `MYSQL_USERNAME`, and `MYSQL_PASSWORD`. A template is `.env.example`. Local `.env` files are gitignored.

## Implementation choices the design left open

| Topic | Choice |
| --- | --- |
| Login identifier | Single unique column `users.login_identifier` (ERD name). The design allowed username or email to be finalized in implementation. |
| Schema mechanism | Hibernate `ddl-auto=update` for local development. No Flyway. |
| Extra indexes | None beyond primary keys, unique constraints, and foreign keys. |
| Product/order FK deletes | No database cascade-delete from `products` onto historical `order_items`. |

## Verification performed

| Check | Result |
| --- | --- |
| Local MySQL | MySQL 8.0.46, service `MySQL80` running. Development database `campus_marketplace` created (utf8mb4). |
| `mvn -B test` | Succeeded. `BackendApplicationTests.contextLoads`: 1 run, 0 failures. Hibernate created the seven tables. Database version reported as 8.0.46. |
| `mvn -B spring-boot:run` | Succeeded. `Started BackendApplication` using Java 22.0.1; JPA `EntityManagerFactory` initialized; Tomcat on port 8080. Process stopped after verification. |
| Tables in `campus_marketplace` | `users`, `categories`, `products`, `carts`, `cart_items`, `orders`, `order_items`. All seven present. Row counts were 0 (no seed data). |

An earlier test attempt failed with `Unsupported character encoding 'utf8mb4'` because JDBC `characterEncoding` must be a Java charset. The URL now uses `characterEncoding=UTF-8` and `connectionCollation=utf8mb4_unicode_ci`.

## Not done in this step

- No users, products, orders, or other seed rows.
- No REST APIs, repositories, services, or frontend database calls.
- No Gemini integration.
- Week 1 documents were not rewritten.
