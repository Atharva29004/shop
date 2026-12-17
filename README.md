# Product Management & Order Processing System
Spring Boot 3, Spring Data JPA/Hibernate, PostgreSQL. Layers: controller → service → repository, with DTOs, custom exceptions and a global handler.

## Setup
Needs JDK 17+, Maven, Docker (or a local PostgreSQL with database/user/password `shop`).

    docker compose up -d
    mvn spring-boot:run

Override with `DB_URL`, `DB_USER`, `DB_PASSWORD`, `SUPER_ADMIN_EMAIL`, `SUPER_ADMIN_PASSWORD`.
A super admin is seeded on first start: `super@shop.com` / `Super@123` (local use only).
Authentication is HTTP Basic. Sample requests are in `requests.http` (IntelliJ or VS Code REST Client), run in order on an empty database.

## DB schema
Hibernate creates the tables (`ddl-auto: update`). All have an `id` identity primary key.

| Table | Columns |
|---|---|
| roles | name (unique) |
| users | name, email (unique), password (BCrypt), role_id → roles, enabled |
| categories | name (unique) |
| products | name, description, price, enabled, category_id → categories |
| inventory | product_id → products (unique), quantity |
| cart | user_id → users (unique) |
| cart_items | cart_id → cart, product_id → products, quantity; unique(cart_id, product_id) |
| addresses | user_id → users, line1, city, state, pincode |
| orders | user_id → users, shipping_address, total, status, payment_reference, created_at |
| order_items | order_id → orders, product_id, product_name, unit_price, quantity |

Order rows snapshot the address, name and price, so later edits don't change history.

## API list (prefix `/api`)
| Access | Endpoints |
|---|---|
| Public | POST /auth/register; GET /categories; GET /products?categoryId= |
| USER | GET /cart; POST /cart/items; PUT, DELETE /cart/items/{id}; GET /cart/validate; GET, POST /addresses; POST /orders/checkout; GET /orders |
| ADMIN, SUPER_ADMIN | GET, POST /admin/products; PUT /admin/products/{id}; PATCH /admin/products/{id}/price, /inventory, /status, /category |
| SUPER_ADMIN | GET /super/roles; GET, POST /super/users; PATCH /super/users/{id}/role, /status; POST /super/categories; PUT, DELETE /super/categories/{id}; GET /super/orders |

## Inventory rules
- Checkout always validates the cart before payment (empty, disabled product, insufficient stock).
- Stock is reduced by a conditional `UPDATE ... WHERE quantity >= ?`, so concurrent buyers cannot oversell.
- Checkout is one transaction: any failure rolls back stock, order and cart.
- The cart row is locked, so a double-submitted checkout cannot create two orders.

## Assumptions and limits
- One role per user and one category per product. The three roles are fixed; "manage roles" means assigning them.
- Payment is mocked. No pagination, automated tests, migrations or order cancellation.
