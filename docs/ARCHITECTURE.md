# FlashCart – System Architecture

## 1. Architecture Overview

FlashCart follows a layered backend architecture built using Spring Boot. It uses PostgreSQL for persistent data storage and Redis for fast inventory operations during flash sales.

The system is designed to handle concurrent purchase requests while maintaining inventory accuracy and preventing overselling.

### High-Level Architecture

```text
                  Client
                    |
                    v
              REST Controllers
                    |
                    v
           Spring Security + JWT
                    |
                    v
              Service Layer
              /     |      \
             /      |       \
            v       v        v
       PostgreSQL  Redis   Outbox
       Database   Cache    Events
            |       ^        |
            |       |        v
            |       +--- Outbox Processor
            |
            v
       Persistent Data
```

## 2. Main Components

### 2.1 Client Layer

The client sends HTTP requests to the backend through REST APIs.

Examples:
- User registration and login
- Product creation and retrieval
- Flash-sale purchase requests

Hoppscotch was used to test the APIs.

### 2.2 Controller Layer

The controller layer receives HTTP requests and sends them to the appropriate service.

Responsibilities:
- Handle incoming API requests.
- Validate request data through configured validation.
- Return appropriate HTTP responses.
- Keep business logic outside controllers.

### 2.3 Security Layer

Spring Security and JWT are used to protect secured endpoints.

Responsibilities:
- Authenticate users.
- Generate and validate JWT tokens.
- Identify authenticated users.
- Restrict access to protected endpoints.

Passwords are stored using hashing rather than plain text.

### 2.4 Service Layer

The service layer contains the application's business logic.

Main responsibilities:
- User management.
- Product management.
- Flash-sale purchase processing.
- Inventory coordination.
- Idempotency checks.
- Redis and database consistency handling.

### 2.5 PostgreSQL Database

PostgreSQL is the primary persistent database and the final authority for product inventory.

It stores application data such as:
- Users
- Products
- Purchase records
- Outbox events

An atomic conditional stock update ensures that inventory cannot be reduced below zero.

This protects inventory even when multiple purchase requests arrive concurrently.

### 2.6 Redis Cache

Redis is used to provide fast inventory operations during flash sales.

Implemented features:
- Product stock caching.
- Stock initialization when required.
- Atomic inventory reservation using a Lua script.
- Inventory synchronization and recovery handling.

Redis improves the speed of inventory operations, while PostgreSQL remains the final authority for stock.

### 2.7 Transactional Outbox

The transactional outbox pattern helps maintain consistency between database operations and Redis synchronization.

How it works:

1. A business operation creates an outbox event.
2. The event is stored in PostgreSQL within the relevant database transaction.
3. An outbox processor reads pending events.
4. The processor performs the required synchronization operation.
5. Successfully handled events are marked as processed.

This helps prevent synchronization events from being lost when database operations succeed but external synchronization fails.

## 3. Flash-Sale Purchase Flow

The purchase flow coordinates authentication, idempotency, inventory reservation, database updates and synchronization.

```text
Client sends purchase request
             |
             v
      JWT Authentication
             |
             v
      Purchase Service
             |
             v
       Idempotency Check
             |
             v
     Inventory Reservation
             |
             v
   PostgreSQL Stock Validation
             |
             v
      Purchase Processing
             |
             v
       Outbox Event
             |
             v
    Redis Synchronization
             |
             v
       HTTP Response
```

### Important Operations

**1. Authentication**

The system identifies the user through JWT authentication.

**2. Idempotency**

An idempotency key identifies a purchase operation.

- Reusing the same key for the same product returns the existing purchase result.
- Reusing the same key for a different product returns HTTP 409 Conflict.

**3. Inventory Validation**

PostgreSQL uses an atomic conditional stock update to prevent inventory from becoming negative.

**4. Synchronization**

Redis inventory and PostgreSQL inventory are coordinated through the implemented synchronization and recovery mechanisms.

**5. Response**

The API returns the appropriate response, such as successful purchase or out-of-stock conflict.

## 4. Concurrency and Overselling Prevention

A flash sale can generate many purchase requests simultaneously.

Without proper concurrency control, multiple requests could read the same available stock and cause overselling.

FlashCart addresses this using:

- Atomic Redis inventory reservation through Lua scripting.
- Atomic PostgreSQL conditional stock updates.
- Transaction management.
- PostgreSQL advisory transaction locks for idempotency coordination.

PostgreSQL's conditional stock update acts as the final inventory protection.

## 5. Idempotency Architecture

Idempotency prevents duplicate processing when clients retry purchase requests.

The system checks the combination of user and idempotency key.

| Situation | Expected result |
|---|---|
| New idempotency key | Process purchase |
| Same key and same product | Return existing purchase |
| Same key and different product | HTTP 409 Conflict |

This prevents accidental duplicate purchases caused by repeated requests.

## 6. Failure Handling and Recovery

The system includes mechanisms to handle important failure scenarios:

- Out-of-stock purchase requests.
- Duplicate purchase requests.
- Idempotency key conflicts.
- Redis synchronization failures.
- Database transaction rollback.
- Inventory synchronization and recovery.
- Product deletion protection.

The transactional outbox and recovery logic help maintain consistency when synchronization operations fail.

## 7. Testing and Verification

The system was tested using Hoppscotch, JMeter and Maven.

### Concurrency Test

| Test detail | Result |
|---|---:|
| Total purchase requests | 100 |
| Initial stock | 10 |
| Successful purchases | 10 |
| Out-of-stock responses | 90 |
| Final stock | 0 |
| Overselling | No |

### Build Verification

Command:

```bash
./mvnw clean verify
```

Result: BUILD SUCCESS.

## 8. Technology Summary

| Component | Technology |
|---|---|
| Backend framework | Spring Boot |
| Programming language | Java 17 |
| Security | Spring Security + JWT |
| Database | PostgreSQL |
| Cache | Redis (Memurai on Windows) |
| Build tool | Maven |
| API testing | Hoppscotch |
| Load testing | Apache JMeter |

## 9. Conclusion

FlashCart uses a layered backend architecture combining Spring Boot, PostgreSQL and Redis to handle flash-sale purchase operations.

The implementation focuses on concurrency control, inventory accuracy, idempotency, authentication, transactional consistency and failure recovery.

Core backend development and verification are complete. Cloud deployment, CI/CD, monitoring and multi-instance deployment are future improvements.