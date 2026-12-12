# Online Food Ordering System - Backend

REST API for an online food ordering system, built for the CMJD Assignment 1.

## Tech stack

- Java 21
- Spring Boot 4 (Spring Web MVC, Spring Data JPA, Spring Security, Validation)
- MySQL
- JWT authentication (jjwt) with BCrypt password hashing
- Lombok, Maven

## Features

- Sign up / sign in with JWT (stateless)
- Two roles: `ADMIN` and `CUSTOMER` (role-based access with `@PreAuthorize`)
- Food and Category management (admin), browsing (all users)
- Cart per user (One-to-One with User)
- Place orders (from sent items or from the cart), order status tracking
- Payments for orders
- User management (admin)
- Layered architecture: Controller -> Service -> Repository
- Logging with SLF4J, global exception handling with clean JSON errors

## Data model

| Entity | Relationships |
|---|---|
| User | role: ADMIN / CUSTOMER |
| Category | One Category -> Many Foods |
| Food | status: AVAILABLE / OUT_OF_STOCK |
| Cart | One-to-One with User, One Cart -> Many CartItems |
| CartItem | Many -> One Cart, Many -> One Food |
| Order | Many -> One User, status: PLACED / PREPARING / DELIVERED / CANCELLED |
| OrderItem | Many -> One Order, Many -> One Food (stores price at order time) |
| Payment | One-to-One with Order, status: PENDING / COMPLETED / FAILED |

## Getting started

### Requirements

- JDK 21
- MySQL (running on port 3306)
- Maven (or use IntelliJ IDEA's bundled Maven)

### 1. Create the database

```sql
CREATE DATABASE food_ordering;
```

Tables are created automatically by Hibernate (`ddl-auto=update`).

### 2. Add your private settings

Secrets are **not** stored in the repository. Create this file:

`src/main/resources/application-local.properties`

(copy `application-local.properties.example` and fill in your values)

```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
jwt.secret=PUT_A_LONG_RANDOM_STRING_HERE_AT_LEAST_64_CHARACTERS
```

This file is listed in `.gitignore`, so it is never committed.

### 3. Run

```bash
mvn spring-boot:run
```

or press Run in IntelliJ IDEA on `FoodOrderingBackendApplication`.

The API starts on `http://localhost:8080`.

### Default admin account

Created automatically on first start:

| Email | Password |
|---|---|
| admin@food.com | Admin@123 |

Change this password for any real deployment. New sign-ups always get the `CUSTOMER` role.

## API overview

Send the token from sign-in as `Authorization: Bearer <token>` on every protected request.

### Auth (public)

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Sign up (`name`, `email`, `password`) |
| POST | `/api/auth/login` | Sign in, returns `token`, `name`, `email`, `role` |

### Categories

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/categories`, `/api/categories/{id}` | Any signed-in user |
| POST / PUT / DELETE | `/api/categories`, `/api/categories/{id}` | ADMIN |

### Foods

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/foods` (optional `?categoryId=`), `/api/foods/{id}` | Any signed-in user |
| POST / PUT / DELETE | `/api/foods`, `/api/foods/{id}` | ADMIN |

### Cart (of the signed-in user)

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/cart` | View cart with total |
| POST | `/api/cart/items` | Add item (`foodId`, `quantity`) |
| PUT | `/api/cart/items/{foodId}` | Change quantity |
| DELETE | `/api/cart/items/{foodId}` | Remove item |
| DELETE | `/api/cart` | Clear cart |

### Orders

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/orders` | Place order from `items`, or from the cart if no items are sent |
| GET | `/api/orders/my` | Own orders |
| GET | `/api/orders` | ADMIN: all orders |
| GET | `/api/orders/{id}` | Owner or ADMIN |
| PUT | `/api/orders/{id}/status` | ADMIN (`PLACED`, `PREPARING`, `DELIVERED`, `CANCELLED`) |
| PUT | `/api/orders/{id}/cancel` | Owner, only while `PLACED` |

### Payments

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/payments` | Owner of the order (`orderId`, `amount`, `method`) |
| GET | `/api/payments/order/{orderId}` | Owner or ADMIN |
| GET | `/api/payments` | ADMIN |
| PUT | `/api/payments/{id}/status` | ADMIN |

`CASH` payments stay `PENDING` (pay on delivery); other methods such as `CARD` are `COMPLETED` immediately. The amount must equal the order total.

### Users

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/users/me` | Signed-in user |
| GET | `/api/users`, `/api/users/{id}` | ADMIN |
| DELETE | `/api/users/{id}` | ADMIN (not yourself, not users with orders) |

## Error format

```json
{
  "timestamp": "2026-12-12T21:41:26",
  "status": 404,
  "message": "Food not found: 99"
}
```

Typical statuses: 400 validation / bad request, 401 not signed in, 403 no permission, 404 not found, 409 conflict.

## Frontend

The React frontend is in a separate repository: `food-ordering-frontend`.
CORS is enabled for `http://localhost:5173`.
