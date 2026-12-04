# Product Management & Order Processing System

Role-based product, cart and order backend built with Spring Boot, Spring Data JPA, Hibernate and Postgresql. Inventory is validated at the cart and at checkout, and reduced only after a successful order.

## Tech stack

Java 21, Spring Boot, Spring Web, Spring Data JPA (Hibernate), Spring Security with JWT, Bean Validation, Lombok, Postgresql, Maven.

## Architecture

Layered: `controller` > `service` (interface + `impl`) > `repository` > `entity`. Requests and responses use DTOs (Java records), `mapper` converts entities to DTOs, and a `@RestControllerAdvice` returns one error format for every failure.

## Setup

1. Install JDK 21, Maven and PostgresqlL.
2. Create the database:
   ```sql
   CREATE DATABASE product_order_db;
   ```
3. Set your values in `src/main/resources/application.properties`, or use environment variables `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`.
4. Run:
   ```bash
   mvn spring-boot:run
   ```
5. The API starts on `http://localhost:8081`. Tables are created automatically. Roles, a Super Admin and sample data are seeded on startup.

### Default accounts

| Role | Email | Password |
|---|---|---|
| SUPER_ADMIN | superadmin@example.com | SuperAdmin@123 |
| ADMIN | admin@example.com | Admin@1234 |
| USER | user@example.com | User@1234 |

## Roles and permissions

| Capability | USER | ADMIN | SUPER_ADMIN |
|---|---|---|---|
| Browse active products by category | Yes | Yes | Yes |
| Cart, addresses, checkout, own orders | Yes | Yes | Yes |
| Add/update products, price, inventory, enable/disable | No | Yes | Yes |
| Manage categories | No | No | Yes |
| Manage users and roles | No | No | Yes |
| View all orders | No | No | Yes |

The role hierarchy is `SUPER_ADMIN > ADMIN > USER`.

## Inventory rules

- Stock is reduced only when an order is placed successfully.
- Checkout fails when stock is insufficient.
- The cart is validated (empty cart, inactive products, stock) before an order is created.
- Stock rows are locked during checkout (`SELECT ... FOR UPDATE`) and also protected with `@Version`, so concurrent checkouts cannot oversell.
- Order, order items, stock reduction and cart clearing happen in one transaction.
- Order items store `priceAtPurchase`, so later price changes do not affect old orders.

## Database schema

| Table | Columns |
|---|---|
| roles | id (PK), name (unique: USER, ADMIN, SUPER_ADMIN) |
| users | id (PK), name, email (unique), password (BCrypt), enabled, role_id (FK roles) |
| categories | id (PK), name (unique), description |
| products | id (PK), name, description, price DECIMAL(12,2), active, category_id (FK categories) |
| inventory | id (PK), product_id (FK products, unique), quantity, version |
| cart | id (PK), user_id (FK users, unique) |
| cart_items | id (PK), cart_id (FK cart), product_id (FK products), quantity, unique(cart_id, product_id) |
| addresses | id (PK), user_id (FK users), line1, line2, city, state, postal_code, country |
| orders | id (PK), user_id (FK users), address_id (FK addresses), total_amount, status, created_at |
| order_items | id (PK), order_id (FK orders), product_id (FK products), quantity, price_at_purchase |

Relationships: users N:1 roles, products N:1 categories, products 1:1 inventory, users 1:1 cart, cart 1:N cart_items, users 1:N addresses, users 1:N orders, orders 1:N order_items.

## Error format

```json
{
  "timestamp": "2026-12-02T18:55:57",
  "status": 409,
  "error": "Conflict",
  "message": "Insufficient stock for 'Smartphone'. Requested: 5, available: 2",
  "path": "/api/cart/items",
  "details": { "productId": "1", "requested": "5", "available": "2" }
}
```

| Status | Meaning |
|---|---|
| 400 | Validation failure, invalid cart, bad parameters |
| 401 | Missing, invalid or expired token, or wrong credentials |
| 403 | Role not allowed |
| 404 | Resource not found |
| 409 | Duplicate, insufficient stock, concurrent update |

## API list

Send `Authorization: Bearer <token>` on every endpoint except `/api/auth/**`.

### Auth

| Method | Endpoint | Access |
|---|---|---|
| POST | /api/auth/register | Public |
| POST | /api/auth/login | Public |

### Categories

| Method | Endpoint | Access |
|---|---|---|
| GET | /api/categories | Any logged-in user |
| GET | /api/categories/{id} | Any logged-in user |
| POST | /api/categories | SUPER_ADMIN |
| PUT | /api/categories/{id} | SUPER_ADMIN |
| DELETE | /api/categories/{id} | SUPER_ADMIN |

### Products

| Method | Endpoint | Access |
|---|---|---|
| GET | /api/products?categoryId=&page=&size=&sortBy=&direction= | USER+ (active only) |
| GET | /api/products/{id} | USER+ (active only) |
| GET | /api/admin/products | ADMIN+ (all) |
| GET | /api/admin/products/{id} | ADMIN+ |
| POST | /api/admin/products | ADMIN+ |
| PUT | /api/admin/products/{id} | ADMIN+ |
| PATCH | /api/admin/products/{id}/price | ADMIN+ |
| PATCH | /api/admin/products/{id}/status | ADMIN+ |

### Inventory

| Method | Endpoint | Access |
|---|---|---|
| GET | /api/admin/inventory/{productId} | ADMIN+ |
| PUT | /api/admin/inventory/{productId} | ADMIN+ |
| PATCH | /api/admin/inventory/{productId}/adjust | ADMIN+ |
| GET | /api/admin/inventory/low-stock?threshold= | ADMIN+ |

### Cart

| Method | Endpoint | Access |
|---|---|---|
| GET | /api/cart | USER+ |
| POST | /api/cart/items | USER+ |
| PUT | /api/cart/items/{itemId} | USER+ |
| DELETE | /api/cart/items/{itemId} | USER+ |
| DELETE | /api/cart | USER+ |
| GET | /api/cart/validate | USER+ |

### Addresses

| Method | Endpoint | Access |
|---|---|---|
| GET | /api/addresses | USER+ |
| POST | /api/addresses | USER+ |
| PUT | /api/addresses/{id} | USER+ |
| DELETE | /api/addresses/{id} | USER+ |

### Orders

| Method | Endpoint | Access |
|---|---|---|
| POST | /api/orders/checkout | USER+ |
| GET | /api/orders | USER+ (own orders) |
| GET | /api/orders/{id} | USER+ (own order) |

### Super Admin

| Method | Endpoint | Access |
|---|---|---|
| GET | /api/super-admin/users?page=&size= | SUPER_ADMIN |
| GET | /api/super-admin/users/{id} | SUPER_ADMIN |
| GET | /api/super-admin/users/roles | SUPER_ADMIN |
| POST | /api/super-admin/users | SUPER_ADMIN |
| PATCH | /api/super-admin/users/{id}/role | SUPER_ADMIN |
| PATCH | /api/super-admin/users/{id}/status | SUPER_ADMIN |
| GET | /api/super-admin/orders?page=&size= | SUPER_ADMIN |
| GET | /api/super-admin/orders/{id} | SUPER_ADMIN |

## Sample requests

Register:
```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"John","email":"john@example.com","password":"Password@123"}'
```

Login:
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"User@1234"}'
```

Create category (SUPER_ADMIN):
```bash
curl -X POST http://localhost:8081/api/categories \
  -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"name":"Toys","description":"Kids toys"}'
```

Create product (ADMIN):
```bash
curl -X POST http://localhost:8081/api/admin/products \
  -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"name":"Phone","description":"Smartphone","price":499.99,"categoryId":1,"quantity":50}'
```

Disable product:
```bash
curl -X PATCH http://localhost:8081/api/admin/products/1/status \
  -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"active":false}'
```

Adjust stock:
```bash
curl -X PATCH http://localhost:8081/api/admin/inventory/1/adjust \
  -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"delta":10}'
```

List products by category:
```bash
curl "http://localhost:8081/api/products?categoryId=1&page=0&size=10" \
  -H "Authorization: Bearer <token>"
```

Add to cart:
```bash
curl -X POST http://localhost:8081/api/cart/items \
  -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"productId":1,"quantity":2}'
```

Update cart item:
```bash
curl -X PUT http://localhost:8081/api/cart/items/1 \
  -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"quantity":3}'
```

Validate cart:
```bash
curl http://localhost:8081/api/cart/validate -H "Authorization: Bearer <token>"
```

Add address:
```bash
curl -X POST http://localhost:8081/api/addresses \
  -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"line1":"12 MG Road","city":"Mumbai","state":"Maharashtra","postalCode":"400001","country":"India"}'
```

Checkout:
```bash
curl -X POST http://localhost:8081/api/orders/checkout \
  -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"addressId":1}'
```

Create an admin (SUPER_ADMIN):
```bash
curl -X POST http://localhost:8081/api/super-admin/users \
  -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"name":"Admin One","email":"admin1@example.com","password":"Admin@1234","role":"ADMIN"}'
```

Change a user's role (SUPER_ADMIN):
```bash
curl -X PATCH http://localhost:8081/api/super-admin/users/2/role \
  -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"role":"ADMIN"}'
```

View all orders (SUPER_ADMIN):
```bash
curl "http://localhost:8081/api/super-admin/orders?page=0&size=10" \
  -H "Authorization: Bearer <token>"
```

## Not included (out of scope)

Payment gateway integration, order cancellation, refresh tokens, and automated tests.