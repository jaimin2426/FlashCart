# FlashCart – High-Concurrency Flash Sale Backend

FlashCart is a backend-focused e-commerce flash-sale system built with Spring Boot. It is designed to handle concurrent purchase requests while maintaining accurate inventory, preventing overselling, and improving reliability through Redis, PostgreSQL, idempotency, and the Transactional Outbox Pattern.

## Key Features

- **Product Management:** Create, retrieve, update, and delete products.
- **User Authentication:** User registration, password hashing, and JWT-based authentication.
- **Inventory Management:** Redis-based inventory operations with atomic Lua-script reservations.
- **Overselling Prevention:** Atomic stock updates in PostgreSQL.
- **Idempotent Purchases:** Prevent duplicate purchases when the same request is retried.
- **Transactional Outbox:** Reliable inventory synchronization and recovery.
- **Exception Handling:** Centralized exception handling and meaningful HTTP responses.
- **Concurrency Testing:** Apache JMeter testing with simultaneous purchase requests.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot 4.0.9 | Backend framework |
| Spring Security | Authentication and security |
| JWT | Token-based authentication |
| PostgreSQL | Persistent database |
| Redis / Memurai | Fast inventory operations |
| Spring Data JPA | Database operations |
| Maven | Build and dependency management |
| Apache JMeter | Concurrency testing |
| Hoppscotch | API testing |

## System Architecture

```text
              Client
                |
                v
          Spring Boot API
                |
        +-------+-------+
        |               |
        v               v
   PostgreSQL          Redis
   (Persistent)     (Inventory)
        |               |
        +-------+-------+
                |
                v
       Transactional Outbox
                |
                v
      Inventory Synchronization
```

PostgreSQL maintains persistent inventory and purchase records. Redis supports fast inventory reservation, while database-level atomic updates protect against overselling. The Transactional Outbox Pattern supports reliable synchronization and recovery.

## Concurrency Testing Results

A load test was performed using Apache JMeter.

**Test scenario:**
- Initial product stock: 10
- Concurrent purchase requests: 100
- Requests submitted against the same product

**Observed results:**

| Result | Requests |
|---|---:|
| Successful purchases (HTTP 200) | 10 |
| Out-of-stock responses (HTTP 409) | 90 |
| Final inventory | 0 |
| Overselling | 0 |

The test demonstrated that the system accepted only the available stock and rejected the remaining purchase requests.

## API Endpoints

### User APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users/register` | Register a user |
| POST | `/api/users/login` | Authenticate a user |

### Product APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/products` | Create a product |
| GET | `/api/products` | Retrieve products |
| GET | `/api/products/{id}` | Retrieve a product |
| PUT | `/api/products/{id}` | Update a product |
| DELETE | `/api/products/{id}` | Delete a product |
| POST | `/api/products/{id}/purchase` | Purchase a product |

Purchase requests require JWT authentication and an `Idempotency-Key` header.

## Run Locally

### Prerequisites

- Java 17
- PostgreSQL
- Redis-compatible server (Redis or Memurai)
- Git

### 1. Clone the repository

```bash
git clone https://github.com/jaimin2426/FlashCart.git
cd FlashCart
```

### 2. Create the PostgreSQL database

```sql
CREATE DATABASE flashcart;
```

### 3. Configure environment variables

Set these environment variables before starting the application:

| Variable | Description |
|---|---|
| `DB_USERNAME` | PostgreSQL username |
| `DB_PASSWORD` | PostgreSQL password |
| `JWT_SECRET` | Private JWT signing secret |

Make sure PostgreSQL and Redis are running.

The application configuration uses `localhost:5432` for PostgreSQL and `localhost:6379` for Redis by default.

### 4. Build the project

Windows:

```powershell
.\mvnw.cmd clean verify
```

### 5. Run the application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The application uses the default Spring Boot port unless configured otherwise.

## Project Structure

```text
FlashCart/
├── .mvn/
├── docs/
│   ├── API_DOCUMENTATION.md
│   ├── ARCHITECTURE.md
│   ├── PROJECT_JOURNEY.md
│   └── PROJECT_OVERVIEW.md
├── src/
│   ├── main/
│   │   ├── java/com/flashcart/flashcart/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   └── test/
├── .gitignore
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## Documentation

Detailed project documentation is available in the `docs/` directory:

- [Project Overview](docs/PROJECT_OVERVIEW.md)
- [System Architecture](docs/ARCHITECTURE.md)
- [API Documentation](docs/API_DOCUMENTATION.md)
- [Project Development Journey](docs/PROJECT_JOURNEY.md)

## Current Status

Core backend development, reliability implementation, concurrency testing, and project documentation are completed.

Deployment is planned as a future step.

## Author

**Jaimin Patel**

GitHub: [@jaimin2426](https://github.com/jaimin2426)

Project Repository: [FlashCart](https://github.com/jaimin2426/FlashCart)
