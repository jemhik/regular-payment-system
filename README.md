# Regular Payments System

A microservices-based system for managing scheduled payments with automated write-offs.

## 🎯 Overview

The system processes regular payments automatically based on configured schedules. It consists of three microservices communicating via REST APIs with PostgreSQL as the database.

## 🏗️ Architecture

```
┌─────────────────┐      ┌──────────────────┐      ┌─────────────┐
│   Regulatory    │─────▶│  Business Logic  │─────▶│  DAO Service │
│   (Scheduler)   │      │    (Validation)  │      │  (Database)  │
│   Port 8083     │      │    Port 8082     │      │  Port 8081   │
└─────────────────┘      └──────────────────┘      └─────────────┘
```

### Services

**DAO Service** (Port 8081)
- Data persistence layer
- Direct database access
- CRUD operations for payments and transactions

**Business Logic Service** (Port 8082)
- Payment validation
- Write-off processing
- Transaction management

**Regulatory Module** (Port 8083)
- Scheduled payment processor (runs every minute)
- Triggers automated write-offs

## 🛠️ Tech Stack

- Java 21
- Spring Boot 3.2.0
- Spring Cloud OpenFeign
- Spring Data JPA
- PostgreSQL 16
- Maven 3.9+
- Docker & Docker Compose

## 🚀 Quick Start

### Prerequisites
- Java 21+
- Maven 3.9+
- Docker & Docker Compose

### Installation

1. **Clone the repository**
   ```bash
   cd regular-payment-system
   ```

2. **Build the services**
   ```bash
   mvn clean install
   ```

3. **Start PostgreSQL**
   ```bash
   docker-compose up -d postgres
   ```

4. **Run the services** (in separate terminals)
   ```bash
   # DAO Service
   cd dao-service && mvn spring-boot:run

   # Business Logic Service
   cd business-logic-service && mvn spring-boot:run

   # Regulatory Module
   cd regulatory-module && mvn spring-boot:run
   ```

## 📊 Database Schema

**Payment Instructions Table**
- Payer information (name, tax ID, card number)
- Recipient details (account, MFO, EDRPOU, name)
- Debit period (e.g., "5 minutes", "1 day")
- Payment amount

**Transactions Table**
- Links to payment instruction
- Transaction timestamp
- Amount and status

## 🔌 API Endpoints

### DAO Service (8081)
```
GET/POST/PUT/DELETE  /api/dao/payments
GET/POST            /api/dao/transactions
```

### Business Logic (8082)
```
GET/POST/PUT/DELETE  /api/business/payments
GET                  /api/business/transactions
POST                 /api/business/transactions/write-off/{id}
```

## ⚙️ Configuration

Update `application.properties` in each service:

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/regular_payments
spring.datasource.username=postgres
spring.datasource.password=postgres

# Service Ports
server.port=8081  # DAO Service
server.port=8082  # Business Logic
server.port=8083  # Regulatory Module
```

## 🧪 Testing

```bash
# Run all tests
mvn test

# Test specific service
cd dao-service && mvn test
```

## 📝 Usage Example

1. Create a payment instruction via Business Logic API
2. The Regulatory scheduler automatically checks for due payments
3. Write-offs are processed when the debit period expires
4. Transactions are recorded in the database

## 🐛 Troubleshooting

**Service won't start**
- Check if ports 8081-8083 are available
- Verify PostgreSQL is running

**Database connection failed**
- Confirm PostgreSQL credentials in `application.properties`
- Check database exists: `regular_payments`

**Services can't communicate**
- Ensure all services are running
- Verify OpenFeign client URLs in configuration

## 📄 License

[Your License Here]
# regular-payment-system
