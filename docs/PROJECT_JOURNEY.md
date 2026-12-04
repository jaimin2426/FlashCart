# FlashCart – Project Journey, Problem Solving and Development Process

## 1. Why Did We Create FlashCart?

FlashCart was created to understand and solve one of the important challenges in backend engineering: handling high traffic during flash sales without selling more products than are actually available.

In an e-commerce flash sale, a product may have very limited stock but thousands of customers may try to purchase it simultaneously.

For example:

- Available stock: 10 products
- Incoming purchase requests: 100
- Expected successful purchases: 10
- Remaining stock: 0

A poorly designed backend might allow multiple requests to read the same stock value and approve more purchases than the available inventory.

This problem is known as **overselling**.

We created FlashCart to understand this real-world problem and build a backend system that handles concurrent requests while maintaining inventory accuracy.

## 2. Problems We Wanted to Solve

During the planning stage, we identified several important backend challenges.

| Problem | Why It Matters |
|---|---|
| Overselling | More products could be sold than available stock |
| Concurrent requests | Multiple customers may purchase simultaneously |
| Duplicate requests | Retrying a request could create duplicate purchases |
| Slow inventory operations | Database-only operations can become a bottleneck |
| Database and cache inconsistency | Redis and PostgreSQL could contain different stock values |
| Failure during synchronization | A failed synchronization operation could leave data inconsistent |
| Unauthorized access | Purchase operations should identify authenticated users |

Our objective was to implement solutions for these problems rather than simply create basic CRUD APIs.

## 3. How Did We Approach the Project?

We followed a step-by-step development process.

### Step 1: Build the Backend Foundation

We started with a Spring Boot application using Java 17 and Maven.

We configured PostgreSQL as the primary database and created the initial project structure.

**Implemented:**
- Spring Boot application setup.
- PostgreSQL database connection.
- Entity and repository layers.
- REST controller and service layers.
- Maven build configuration.

**Why?**

We needed a stable backend foundation before implementing complex purchase operations.

### Step 2: Implement Product Management

We created product APIs to support:

- Creating products.
- Retrieving all products.
- Retrieving a product by ID.
- Updating products.
- Deleting products.

We also implemented request validation and exception handling.

**Problem solved:** The application could now manage product information through REST APIs.

### Step 3: Implement User Management and Authentication

We implemented user registration and login.

We used password hashing to avoid storing plain-text passwords and JWT for authentication.

**Problem solved:** The system could identify users and protect secured operations.

### Step 4: Implement Flash-Sale Inventory Management

This was the central challenge of FlashCart.

We implemented purchase processing using an atomic conditional stock update in PostgreSQL.

Instead of simply reading the stock and then updating it, the database checks whether sufficient stock is available as part of the update operation.

**Problem solved:** Concurrent requests cannot reduce the database stock below zero.

### Step 5: Test Concurrent Purchase Requests

We used Apache JMeter to simulate multiple purchase requests.

**Test configuration:**

- Initial stock: 10
- Total requests: 100

**Actual result:**

| Result | Count |
|---|---:|
| Successful purchases | 10 |
| Out-of-stock responses | 90 |
| Final stock | 0 |
| Overselling | No |

This test helped verify that the database inventory protection worked under concurrent requests.

### Step 6: Introduce Redis

We introduced Redis to support faster inventory operations.

Our development environment used Memurai Developer on Windows as a Redis-compatible server.

We implemented:
- Redis stock caching.
- Inventory initialization.
- Atomic stock reservation using Lua scripting.
- Redis and PostgreSQL coordination.

**Why Redis?**

Redis provides fast in-memory operations. Lua scripting allows related inventory operations to execute atomically within Redis.

PostgreSQL remained the final authority for persistent inventory.

### Step 7: Improve Reliability

After implementing the main purchase flow, we focused on reliability.

We worked on:

**1. Idempotency**

Prevented duplicate purchase processing when the same request was retried.

We also handled the case where the same idempotency key was reused for a different product by returning HTTP 409 Conflict.

**2. Transactional Outbox**

Implemented an outbox mechanism to record synchronization events in PostgreSQL and process them separately.

This helps avoid losing synchronization events when an external operation fails.

**3. Redis Recovery and Consistency**

Implemented synchronization and recovery handling for Redis failures and database/cache inconsistencies.

**4. Transaction Management**

Tested rollback behaviour to verify that failed operations do not leave partial database changes.

**5. Additional Protection**

Implemented product deletion protection and Redis cleanup handling.

## 4. Tools and Technologies Used

We selected tools based on the requirements of the project.

| Tool / Technology | Purpose |
|---|---|
| Java 17 | Backend programming language |
| Spring Boot | Backend application framework |
| Spring Security | Authentication and endpoint security |
| JWT | Token-based authentication |
| Spring Data JPA | Database interaction |
| PostgreSQL | Persistent database and inventory authority |
| Redis | In-memory inventory operations |
| Memurai Developer | Redis-compatible server on Windows |
| Lua | Atomic Redis inventory operations |
| Maven | Dependency management and project build |
| Apache JMeter | Concurrent request and load testing |
| Hoppscotch | REST API testing |
| IntelliJ IDEA / VS Code | Development and code editing |
| Docker Desktop | Considered for local Redis setup; Memurai was used instead |

## 5. How Did We Find Solutions to Problems?

We did not solve every problem by immediately adding more technologies.

Our approach was:

1. Identify the actual problem.
2. Understand why it happens.
3. Select an appropriate technical solution.
4. Implement the solution in a small part of the application.
5. Test it using API requests or automated tests.
6. Observe the result.
7. Fix problems and test again.

### Example: Solving Overselling

**Problem:**

Multiple users could attempt to purchase the same limited-stock product simultaneously.

**Initial concern:**

A normal read-then-update approach could allow multiple requests to observe the same available stock.

**Solution:**

We implemented an atomic conditional stock update in PostgreSQL.

We also introduced Redis atomic reservation using Lua scripting as part of the inventory flow.

**Verification:**

We used JMeter to send 100 concurrent purchase requests against stock of 10.

**Result:**

Only 10 purchases succeeded, 90 requests received out-of-stock responses, and the final database stock was zero.

This provided evidence that the database inventory protection prevented overselling in the tested scenario.

### Example: Solving Duplicate Purchases

**Problem:**

A client might retry a purchase request because it did not receive the original response.

**Solution:**

We implemented idempotency using a user-specific idempotency key.

**Verification:**

- Reusing the same key for the same product returned the existing purchase result.
- Reusing the same key for another product returned HTTP 409 Conflict.

This prevented the same idempotency key from being used to create a different purchase operation.

## 6. Testing and Verification

We used different tools for different testing requirements.

| Testing Activity | Tool | Purpose |
|---|---|---|
| API testing | Hoppscotch | Verify endpoints and HTTP responses |
| Concurrent testing | Apache JMeter | Simulate simultaneous purchase requests |
| Database verification | PostgreSQL | Verify stock and persistent records |
| Cache verification | Memurai CLI | Check Redis connectivity and inventory keys |
| Build verification | Maven | Compile, test and verify the application |

Final build command:

```powershell
.\mvnw.cmd clean verify
```

Result:

```text
BUILD SUCCESS
```

## 7. What Did We Learn?

Through this project, we gained practical experience with:

- Designing REST APIs using Spring Boot.
- Connecting a backend application to PostgreSQL.
- Implementing JWT authentication.
- Understanding concurrent requests.
- Preventing overselling using atomic database operations.
- Using Redis and Lua scripts for atomic in-memory operations.
- Handling duplicate requests through idempotency.
- Understanding the transactional outbox pattern.
- Managing database transactions and rollback.
- Testing APIs and concurrent workloads.
- Debugging integration and synchronization issues.

## 8. Final Outcome

FlashCart evolved from a basic Spring Boot backend into a flash-sale backend system with inventory protection, Redis integration, idempotency and reliability mechanisms.

The core backend implementation and verification were completed.

The final Maven verification returned BUILD SUCCESS, and the concurrency test demonstrated that the system did not oversell the tested inventory.

### Future Improvements

The following activities are outside the completed core implementation:

- Cloud deployment.
- CI/CD pipeline.
- Production monitoring and logging.
- Multi-instance deployment.
- Further performance benchmarking and optimization.

## 9. Project Summary

**Project Name:** FlashCart

**Category:** Backend Engineering | E-commerce | High-Concurrency Systems

**Main Objective:** Build a backend system capable of processing flash-sale purchases while protecting inventory from overselling.

**Main Technologies:** Java, Spring Boot, PostgreSQL, Redis, Spring Security, JWT, Maven and JMeter.

**Key Achievement:** Successfully tested 100 concurrent purchase requests against stock of 10, resulting in 10 successful purchases, 90 out-of-stock responses and zero overselling.