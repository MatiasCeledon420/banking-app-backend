# 🏦 Banking Microservices App — Spring Boot

A fully structured banking backend built with **Spring Boot 3** and a **microservices architecture**.

---

## 🏗️ Architecture Overview

```
                        ┌──────────────────────────────────────────────────┐
                        │                  CLIENT / BROWSER                │
                        └─────────────────────┬────────────────────────────┘
                                              │ HTTP
                        ┌─────────────────────▼────────────────────────────┐
                        │              API GATEWAY  :8080                  │
                        │    (Spring Cloud Gateway + Load Balancing)       │
                        └────────┬──────────────────────────┬──────────────┘
                                 │ lb://account-service     │ lb://transaction-service
              ┌──────────────────▼──────────┐   ┌───────────▼─────────────────┐
              │   ACCOUNT SERVICE  :8081    │   │  TRANSACTION SERVICE :8082  │
              │  - Create accounts          │◄──│  - Deposit / Withdraw       │
              │  - Get balance              │   │  - Transfer funds           │
              │  - Credit / Debit           │   │  - Transaction history      │
              │  - Suspend / Close          │   │  (calls Account via Feign)  │
              └────────────┬────────────────┘   └────────────┬────────────────┘
                           │ Kafka events                    │ Kafka events
              ┌────────────▼──────────────────────────────────▼────────────────┐
              │                    APACHE KAFKA                                 │
              │           topics: account-events, transaction-events            │
              └────────────────────────────┬───────────────────────────────────┘
                                           │ consumes
                        ┌──────────────────▼────────────────────────────┐
                        │         NOTIFICATION SERVICE  :8083            │
                        │  - Listens to Kafka events                     │
                        │  - Sends email/SMS alerts (simulated in logs)  │
                        └────────────────────────────────────────────────┘

              ┌──────────────────────────────────────────────────────────┐
              │             DISCOVERY SERVER (Eureka)  :8761             │
              │   All services register here for service discovery       │
              └──────────────────────────────────────────────────────────┘
```

---

## 📦 Services

| Service              | Port | Description                                      |
|----------------------|------|--------------------------------------------------|
| `discovery-server`   | 8761 | Eureka service registry                          |
| `api-gateway`        | 8080 | Single entry point, routing, circuit breakers    |
| `account-service`    | 8081 | Account CRUD, balance management                 |
| `transaction-service`| 8082 | Deposits, withdrawals, transfers via Feign       |
| `notification-service`| 8083| Kafka consumer — logs simulated notifications    |
| Kafka UI             | 9090 | Browse Kafka topics and messages                 |
| Eureka Dashboard     | 8761 | View all registered services                     |

---

## 🚀 Running the Application

### Option A — Docker Compose (recommended)

```bash
# Build and start everything
docker-compose up --build

# Stop
docker-compose down
```

### Option B — Run each service manually

**Prerequisites:** Java 17+, Maven 3.8+, Kafka running on localhost:9092

```bash
# 1. Start Discovery Server first
cd discovery-server && mvn spring-boot:run

# 2. Start API Gateway
cd api-gateway && mvn spring-boot:run

# 3. Start Account Service
cd account-service && mvn spring-boot:run

# 4. Start Transaction Service
cd transaction-service && mvn spring-boot:run

# 5. Start Notification Service
cd notification-service && mvn spring-boot:run
```

> **Without Kafka:** All services still work; Kafka failures are caught and logged as warnings.

---

## 📡 API Reference

All requests go through the **API Gateway at `http://localhost:8080`**

### Accounts — `/api/accounts`

| Method   | Endpoint                          | Description              |
|----------|-----------------------------------|--------------------------|
| `POST`   | `/api/accounts`                   | Create a new account     |
| `GET`    | `/api/accounts`                   | List all accounts        |
| `GET`    | `/api/accounts/{id}`              | Get account by ID        |
| `GET`    | `/api/accounts/number/{number}`   | Get account by number    |
| `GET`    | `/api/accounts/search?name=John`  | Search by owner name     |
| `PATCH`  | `/api/accounts/{id}/credit?amount=500` | Credit balance      |
| `PATCH`  | `/api/accounts/{id}/debit?amount=200`  | Debit balance       |
| `PATCH`  | `/api/accounts/{id}/suspend`      | Suspend an account       |
| `DELETE` | `/api/accounts/{id}`              | Close an account         |

**Create Account — Request Body:**
```json
{
  "ownerName": "Jane Doe",
  "email": "jane@example.com",
  "accountType": "CHECKING",
  "initialDeposit": 1000.00
}
```

### Transactions — `/api/transactions`

| Method | Endpoint                              | Description               |
|--------|---------------------------------------|---------------------------|
| `POST` | `/api/transactions/deposit`           | Deposit money             |
| `POST` | `/api/transactions/withdraw`          | Withdraw money            |
| `POST` | `/api/transactions/transfer`          | Transfer between accounts |
| `GET`  | `/api/transactions`                   | List all transactions     |
| `GET`  | `/api/transactions/{id}`              | Get by ID                 |
| `GET`  | `/api/transactions/reference/{ref}`   | Get by reference number   |
| `GET`  | `/api/transactions/account/{accId}`   | Get account history       |

**Transfer — Request Body:**
```json
{
  "sourceAccountId": "uuid-here",
  "destinationAccountId": "uuid-here",
  "amount": 250.00,
  "description": "Monthly rent"
}
```

---

## 🔑 Design Patterns Used

- **API Gateway Pattern** — single entry point with request routing
- **Service Registry (Eureka)** — dynamic service discovery
- **Feign Client** — declarative HTTP client for inter-service calls
- **Event-Driven Architecture (Kafka)** — async notifications via events
- **Circuit Breaker** — fallback routes in API Gateway
- **Repository Pattern** — clean data access layer
- **DTO Pattern** — request/response separation from domain model

---

## 🗃️ H2 Console (Dev Only)

Each service exposes an H2 in-memory database console:
- Account DB: `http://localhost:8081/h2-console` → JDBC URL: `jdbc:h2:mem:accountdb`
- Transaction DB: `http://localhost:8082/h2-console` → JDBC URL: `jdbc:h2:mem:transactiondb`

---

## 📊 Kafka Topics

| Topic                | Producer             | Consumer             |
|----------------------|----------------------|----------------------|
| `account-events`     | account-service      | notification-service |
| `transaction-events` | transaction-service  | notification-service |

View messages at Kafka UI: `http://localhost:9090`

---

## ⚠️ Notes & Next Steps

For production, consider adding:
- **Spring Security + JWT** authentication on the API Gateway
- **PostgreSQL** instead of H2
- **Resilience4j** circuit breaker with proper metrics
- **Distributed tracing** with Zipkin/Sleuth
- **Config Server** for externalized configuration
- **Rate limiting** on the gateway
