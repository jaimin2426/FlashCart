# FlashCart – High-Concurrency Flash Sale Backend

**Project Status: Completed**

## 1. Project Overview

FlashCart is a backend-focused e-commerce flash sale system built using Java and Spring Boot. It is designed to handle high-concurrency purchase requests while maintaining inventory accuracy and preventing overselling.

The project demonstrates practical backend engineering concepts, including concurrency control, distributed caching, database transactions, authentication, idempotency, and fault recovery.

## 2. Problem Statement

During flash sales, hundreds or thousands of users may attempt to purchase the same limited-stock product simultaneously.

Without proper concurrency management, this can result in:

- Overselling products.
- Incorrect inventory values.
- Duplicate purchases from repeated requests.
- Inconsistency between the database and cache.
- Inventory synchronization failures.

FlashCart addresses these challenges through atomic database operations, Redis-based inventory management, idempotency, and a transactional outbox pattern.

## 3. Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot 4 | Backend framework |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| Spring Data JPA | Database operations |
| PostgreSQL | Primary relational database |
| Redis / Memurai | Inventory caching |
| Maven | Build and dependency management |
| Apache JMeter | Load and concurrency testing |
| Hoppscotch | API testing |

## 4. Implemented Features

### User Management and Security
- User registration and login.
- Secure password hashing.
- JWT-based authentication.
- Protected API endpoints.

### Product Management
- Create, retrieve, update, and delete products.
- Product validation.
- Centralized exception handling.
- Protection against unsafe product deletion.

### Flash Sale and Inventory Management
- Purchase functionality for limited-stock products.
- Atomic stock updates using PostgreSQL.
- Redis-based inventory caching.
- Atomic Redis stock reservation using Lua scripting.
- PostgreSQL and Redis inventory synchronization.

### Reliability and Data Consistency
- Idempotency-key-based duplicate purchase prevention.
- Detection of idempotency keys reused for different products.
- Transactional outbox pattern for inventory synchronization.
- Redis failure and recovery handling.
- Database transaction rollback protection.
- Concurrency-safe inventory management.

## 5. Concurrency Testing

The system was tested using Apache JMeter to simulate simultaneous purchase requests.

**Test scenario:**
- Available stock: 10 units.
- Total purchase requests: 100.

### Test Results

| Result | Requests |
|---|---:|
| Successful purchases (HTTP 200) | 10 |
| Out-of-stock responses (HTTP 409) | 90 |
| Total requests | 100 |

**Outcome:** Exactly 10 purchases succeeded, and 90 requests received out-of-stock responses. No overselling occurred, and the final stock was zero.

## 6. Inventory Architecture

FlashCart uses PostgreSQL as the authoritative source for inventory.

Redis is used as a high-speed inventory cache. Lua scripting supports atomic Redis stock reservations, while a transactional outbox records synchronization events in the same database transaction as the purchase.

This approach helps maintain consistency and recover inventory synchronization after Redis failures.

## 7. Build and Verification

The project was successfully verified using Maven:

```bash
./mvnw clean verify
```

**Build result: BUILD SUCCESS**

The completed development and testing work includes:
- Backend API implementation.
- Authentication and authorization.
- Database integration.
- Redis integration.
- Concurrency and overselling tests.
- Idempotency tests.
- Inventory synchronization and recovery tests.
- Final Maven verification.

## 8. Final Project Outcome

FlashCart successfully demonstrates how to build a reliable backend system for high-concurrency flash sales.

The project implements mechanisms to prevent overselling, avoid duplicate purchases, maintain inventory consistency, and handle synchronization failures.

**Core backend development and verification are complete.**

## 9. Future Scope

Potential future enhancements include:
- Cloud deployment.
- CI/CD pipeline integration.
- Monitoring and observability.
- Distributed deployment with multiple application instances.
- Performance optimization under larger workloads.

---

**Project:** FlashCart  
**Category:** Backend Engineering | E-commerce | High-Concurrency Systems  
**Status:** Completed