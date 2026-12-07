# Swiggy Backend Clone

A food delivery backend system built using **Java, Spring Boot, MongoDB, and Spring Security**. The project implements core food delivery workflows along with intelligent features for fraud detection, restaurant discovery, dynamic pricing, delivery partner assignment, real-time order tracking, and personalized recommendations.

## Overview

This project replicates the backend architecture of a modern food delivery platform. It provides REST APIs for customers, restaurants, administrators, and delivery partners, with authentication and role-based access control.

The system focuses on making food ordering more reliable and efficient through intelligent backend features.

## Tech Stack

| Category | Technologies |
|---|---|
| Language | Java 21 |
| Backend Framework | Spring Boot |
| Database | MongoDB Atlas |
| Security | Spring Security, JWT |
| Real-time Communication | WebSocket, STOMP |
| Build Tool | Maven |
| API Testing | Postman |
| Version Control | Git, GitHub |
| Deployment | Render |

## Key Features

### 1. Fraud Detection & Order Validation
- Calculates risk scores based on suspicious ordering patterns.
- Identifies unusual cancellations, coupon usage, and refund activity.
- Flags suspicious orders for administrative review.
- Supports order approval, rejection, and temporary user restrictions.

### 2. Advanced Restaurant Search
- Search restaurants using cuisine and text-based queries.
- Filter by rating, price, delivery time, and vegetarian options.
- Supports popularity-based discovery.
- Uses MongoDB indexing and aggregation for efficient querying.

### 3. Dynamic Surge Pricing
- Calculates delivery charges based on demand and order volume.
- Supports time-based pricing adjustments.
- Persists calculated delivery charges with orders.

### 4. Smart Delivery Partner Assignment
- Assigns delivery partners based on proximity and availability.
- Considers partner workload and location.
- Supports delivery partner availability updates.
- Handles order decline and reassignment workflows.

### 5. Real-Time Order Tracking
- Supports order lifecycle and status updates.
- Uses WebSocket and STOMP for real-time communication.
- Publishes order updates for customer notifications.

### 6. Restaurant Recommendations
- Recommends restaurants based on customer ordering history.
- Considers cuisine preferences, restaurant popularity, and other relevant signals.
- Excludes previously ordered restaurants according to the recommendation logic.

## Architecture

The application follows a layered architecture:

```text
Client / Postman
      |
      v
REST API Controllers
      |
      v
Service Layer
      |
      v
Repository Layer
      |
      v
MongoDB Atlas
```

Additional components:
- Spring Security and JWT authentication
- WebSocket communication for real-time updates
- Role-based access for customers, administrators, and delivery partners

## Project Structure

```text
src/main/java/com/elevance_skills/swiggy_backend_clone/
│
├── config/
├── controller/
├── dto/
├── model/
├── repository/
├── security/
└── service/
```

## Getting Started

### Prerequisites

- Java 21
- Maven
- MongoDB Atlas account
- Postman

### 1. Clone the repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
cd swiggy_backend_clone
```

### 2. Configure environment variables

Configure the following variables in your local environment or IDE run configuration:

```env
MONGODB_URI=your_mongodb_connection_string
JWT_SECRET=your_jwt_secret
```

Use the exact variable names referenced in your `application.properties`.

Never commit database credentials, JWT secrets, or `.env` files to GitHub.

### 3. Run the application

```bash
mvn clean install
```

```bash
mvn spring-boot:run
```

The application runs locally at:

```text
http://localhost:8083
```

## API Testing

APIs can be tested using Postman.

The backend includes endpoints for:
- User registration and login
- Restaurant and menu operations
- Order creation, retrieval, and cancellation
- Fraud detection and administrative review
- Restaurant search and filtering
- Surge pricing
- Delivery partner assignment
- Order status tracking
- Restaurant recommendations

Protected endpoints require JWT authentication.

## Deployment

The backend is configured for deployment as a Render Web Service.

Deployment requires:
- GitHub repository connection
- Java/Maven build configuration
- MongoDB Atlas connection string
- JWT secret environment variable

Production API URL will be added after successful deployment.

## Project Goal

The goal of this project is to build a scalable, secure, and intelligent food delivery backend while applying practical backend engineering concepts such as REST API development, database design, authentication, business logic, real-time communication, and cloud deployment.

---

**Built with Java and Spring Boot.**
