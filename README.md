# Banking Microservices App

A small banking backend built with **Spring Boot 3** as a way to experiment with and learn about **microservices architecture**.

The project is split into several independent services, each responsible for a specific part of the application. They communicate through HTTP when a direct response is needed, and through **Apache Kafka** for asynchronous events such as notifications.

## Architecture

The application is made up of the following services:

* **Discovery Server** — Uses Eureka to keep track of the available services.
* **API Gateway** — The main entry point for the application. It routes requests to the appropriate service and handles load balancing and fallback routes.
* **Account Service** — Handles bank accounts, including creation, balance management, suspension and closing.
* **Transaction Service** — Handles deposits, withdrawals, transfers and transaction history.
* **Notification Service** — Listens for account and transaction events through Kafka and simulates sending notifications.

## Main Features

### Accounts

The account service provides endpoints to:

* Create and list accounts
* Search accounts by owner name
* Check an account's balance
* Credit or debit an account
* Suspend an account
* Close an account

### Transactions

The transaction service supports:

* Deposits
* Withdrawals
* Transfers between accounts
* Transaction history
* Searching transactions by ID or reference number

The transaction service communicates with the account service using **Feign Client** when it needs to interact with an account.

### Events and Notifications

Account and transaction operations can generate events that are published to Kafka.

The notification service consumes these events and simulates email/SMS notifications by logging them.

## Technologies

* **Java 17**
* **Spring Boot 3**
* **Spring Cloud Gateway**
* **Spring Cloud Netflix Eureka**
* **OpenFeign**
* **Apache Kafka**
* **H2 Database**
* **Maven**
* **Docker / Docker Compose**

## Running the Project

To run the application use Docker Compose:

```bash
docker-compose up --build
```

To stop the application:

```bash
docker-compose down
```

## API

All API requests go through the gateway:

```text
http://localhost:8080
```

## Endpoints

### Accounts

```text
POST   /api/accounts
GET    /api/accounts
GET    /api/accounts/{id}
GET    /api/accounts/number/{number}
GET    /api/accounts/search?name=John
PATCH  /api/accounts/{id}/credit
PATCH  /api/accounts/{id}/debit
PATCH  /api/accounts/{id}/suspend
DELETE /api/accounts/{id}
```

### Transactions

```text
POST /api/transactions/deposit
POST /api/transactions/withdraw
POST /api/transactions/transfer
GET  /api/transactions
GET  /api/transactions/{id}
GET  /api/transactions/reference/{ref}
GET  /api/transactions/account/{accId}
```
