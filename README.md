# Swiggy Backend Clone

A food-delivery backend application built using **Java, Spring Boot, MongoDB, and Spring Security**. It provides REST APIs for authentication, restaurant discovery, order management, fraud detection, dynamic delivery pricing, delivery-partner assignment, real-time order tracking, and personalized restaurant recommendations.

<p align="center">
  <b>Live API:</b>
  <a href="https://swiggy-backend-clone-81tl.onrender.com">Render Deployment</a>
  |
  <a href="https://swiggy-backend-clone-81tl.onrender.com/api/health">Health Check</a>
</p>

## Features

### 1. Authentication and Authorization
- User registration and login.
- JWT-based authentication.
- BCrypt password hashing.
- Role-based access control for administrative endpoints.
- Protected APIs using Spring Security.

### 2. Fraud Detection
- Detects multiple orders within a short time window.
- Identifies repeated coupon usage.
- Evaluates cancellation and refund patterns.
- Calculates fraud-risk scores.
- Flags suspicious orders for manual review.

### 3. Advanced Restaurant Search
- Search by restaurant name and keywords.
- Filter by cuisine.
- Filter by minimum rating.
- Filter by vegetarian availability.
- Filter by maximum delivery time.
- Combine filters and sort results.

Example:
```http
GET /api/restaurants/search?cuisine=Indian&rating=4.0&maxDeliveryTime=40&vegetarian=true&sortBy=rating
```

### 4. Dynamic Surge Pricing
- Configurable base delivery fee.
- Peak-hour pricing multipliers.
- Demand-based pricing using recent order volume.
- Configurable demand thresholds and time windows.
- Administrative surge-pricing settings.

Example:
```http
POST /api/orders/calculate-delivery-fee
```

Request:
```json
{
  "restaurantId": "RESTAURANT_ID"
}
```

### 5. Smart Delivery Assignment
- Automatically assigns eligible delivery partners.
- Considers availability, workload, and distance.
- Updates partner workload after assignment.
- Supports partner rejection and reassignment.

Endpoints:
```http
POST /api/delivery/orders/{orderId}/assign
POST /api/delivery/orders/{orderId}/decline
```

### 6. Real-Time Order Tracking
- Validates permitted order-status transitions.
- Maintains order status history.
- Stores update timestamps and notes.
- Publishes notifications using WebSocket and STOMP.

WebSocket endpoint:
```text
/ws
```

Order subscription:
```text
/topic/orders/{orderId}
```

### 7. Personalized Restaurant Recommendations
- Analyzes customer order history.
- Identifies cuisine preferences.
- Matches previously ordered food items with restaurant tags.
- Calculates recommendation scores using cuisine, food matches, ratings, and popularity.
- Excludes previously ordered restaurants.
- Removes duplicate restaurant recommendations.
- Sorts results by recommendation score.

Endpoint:
```http
GET /api/restaurants/recommendations/{userId}
```

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Programming language |
| Spring Boot | Backend framework |
| Spring Security | Authentication and authorization |
| JWT | Stateless authentication |
| BCrypt | Password hashing |
| MongoDB Atlas | Database |
| Spring Data MongoDB | Database access |
| MongoTemplate | Custom MongoDB queries |
| WebSocket / STOMP | Real-time notifications |
| Maven | Build and dependency management |
| Postman | API testing |
| Render | Cloud deployment |

## Architecture

The application follows a layered architecture:

```text
Client / Postman
       |
       v
Spring Security + JWT Filter
       |
       v
    Controllers
       |
       v
     Services
       |
       v
Repositories / MongoTemplate
       |
       v
     MongoDB
```

For real-time order updates:

```text
Order Status Update
        |
        v
OrderTrackingService
        |
        +----> MongoDB Status History
        |
        +----> STOMP Message Broker
                    |
                    v
             WebSocket Subscribers
```

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Health check |
| POST | `/api/auth/register` | Register a customer |
| POST | `/api/auth/login` | Authenticate a customer |
| POST | `/api/orders/create` | Create an order |
| GET | `/api/orders` | Retrieve customer orders |
| GET | `/api/orders/{orderId}` | Retrieve an order |
| POST | `/api/orders/cancel/{orderId}` | Cancel an order |
| GET | `/api/restaurants/search` | Search and filter restaurants |
| GET | `/api/restaurants/recommendations/{userId}` | Get personalized recommendations |
| POST | `/api/orders/calculate-delivery-fee` | Calculate delivery fee |
| GET | `/api/admin/surge-settings` | View surge settings |
| PUT | `/api/admin/surge-settings` | Update surge settings |
| POST | `/api/delivery/orders/{orderId}/assign` | Assign delivery partner |
| POST | `/api/delivery/orders/{orderId}/decline` | Decline and reassign delivery |
| PUT | `/api/orders/update-status/{orderId}` | Update order status |

**Note:** Protected endpoints require a valid JWT. Administrative endpoints require the ADMIN role.

## Running Locally

### Prerequisites
- Java 21
- Maven
- MongoDB or MongoDB Atlas account
- Git

### 1. Clone the repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
cd YOUR_PROJECT_DIRECTORY
```

### 2. Configure environment

Configure the MongoDB connection and JWT signing secret using the property names expected by the application.

Keep sensitive values in environment variables or an untracked local configuration file. Never commit database credentials, passwords, or JWT secrets.

### 3. Run the application

Using Maven:

```bash
mvn spring-boot:run
```

On Windows, if the Maven wrapper is available:

```bash
mvnw.cmd spring-boot:run
```

### 4. Verify the application

```http
GET http://localhost:8083/api/health
```

Expected response:

```json
{
  "status": "UP",
  "service": "swiggy-backend"
}
```

## Authentication Workflow

1. Register a customer using `/api/auth/register`.
2. Log in using `/api/auth/login`.
3. Copy the JWT returned by the login endpoint.
4. In Postman, select **Authorization → Bearer Token**.
5. Add the token to protected API requests.

Administrative endpoints require an account with the ADMIN role.

## Testing

The APIs were tested using Postman against the deployed Render service.

Tested workflows include:

- Authentication and protected API access.
- Order creation, retrieval, and cancellation.
- Restaurant search and combined filters.
- Fraud detection and risk scoring.
- Dynamic delivery-fee calculation.
- Delivery-partner assignment and reassignment.
- Order lifecycle transitions.
- WebSocket connection and subscriptions.
- Personalized recommendations and duplicate suppression.

## Deployment

**Platform:** Render  
**Database:** MongoDB Atlas

- Live API: https://swiggy-backend-clone-81tl.onrender.com
- Health Check: https://swiggy-backend-clone-81tl.onrender.com/api/health

This repository contains a backend API, not a customer-facing frontend. Use the health-check URL to verify deployment availability and Postman to interact with protected endpoints.

## Future Improvements

- Automated unit and integration tests.
- OpenAPI / Swagger documentation.
- Pagination and caching.
- Centralized logging and monitoring.
- Improved WebSocket subscription authorization.
- Customer-facing frontend integration.

## Author

Developed as part of the ElevanceSkills Technology Internship assignment.
