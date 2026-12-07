# Swiggy Backend Clone

Spring Boot 4.1.1, Java 21, MongoDB, JWT authentication and WebSocket order notifications.

## Configuration

Copy `.env.example` to `.env` for your own reference, then set `MONGODB_URI` and `JWT_SECRET` as environment variables in your IntelliJ Run Configuration. `.env` is intentionally excluded from Git and release ZIP files. Use a long random JWT secret (at least 32 bytes).

The application runs on port `8083` by default.

## Important API notes

All protected REST endpoints require `Authorization: Bearer <JWT>`.

### Create an order

`POST /api/orders/create`

```json
{
  "restaurantId": "RESTAURANT_ID",
  "couponCode": "OPTIONAL_COUPON",
  "items": [
    { "itemId": "MENU_ITEM_ID", "quantity": 2 }
  ]
}
```

The backend reads item names and prices from the restaurant's embedded `menuItems` list. Client-supplied prices and names are not accepted as authoritative values. Add menu items to a restaurant through the admin restaurant create/update API before ordering. Each menu item should contain `id`, `name`, `price`, and `available`.

Restaurant documents also support `latitude` and `longitude`, used for nearest-partner assignment. If no partner is available, the order is retained with `WAITING_FOR_PARTNER` assignment status.

### Order tracking

Admins update status using `PUT /api/orders/update-status/{orderId}`. Authenticated customers receive private notifications by subscribing to `/user/queue/orders` over the authenticated `/ws` WebSocket connection. Do not subscribe to public order topics.

### Delivery partner operations

Delivery partner availability and decline requests use the authenticated principal email; the request body cannot choose another partner's email. Manual assignment is admin-only. Partner records must use the same email as the authenticated partner identity for these operations.

## Feature areas

1. JWT authentication and role-based authorization
2. Fraud risk scoring, review and temporary restrictions
3. Restaurant search and filters
4. Surge delivery pricing
5. Delivery partner assignment and reassignment
6. Order status history and private WebSocket notifications
7. Restaurant recommendations

## Run

Use Java 21 and run `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`) after setting environment variables. Run `./mvnw test` before submission.

This repository has not been runtime-verified against your MongoDB instance in this environment. Validate compilation and the critical API flows in IntelliJ before submission.
