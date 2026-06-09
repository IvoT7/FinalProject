# 📦 Advanced Inventory Management API

### Topic #42 – Challenging Tier (+5% Bonus)

[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-green.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Assignment Tier](https://img.shields.io/badge/Tier-Challenging-blue.svg)]()

An enterprise-grade inventory management backend built with Spring Boot. The system manages products, suppliers, and stock movements while guaranteeing inventory consistency through transactional processing and pessimistic locking.

---

## 📋 Table of Contents

* Features
* Business Invariant
* Technology Stack
* API Endpoints
* Security
* Running the Application
* Swagger & Database Console
* Testing with cURL
* Concurrency Strategy
* Assignment Requirements

---

# ✨ Features

✅ Product Management

✅ Supplier Management

✅ Stock Movement Tracking

✅ Inventory Audit Trail

✅ Soft Delete Support

✅ Pagination & Filtering

✅ Global Exception Handling

✅ API Key Authentication

✅ Monthly Movement Reporting

✅ Concurrency-Safe Inventory Updates

---

# 🔒 Business Invariant

> The stock quantity of a product must never become negative.

Any stock movement that would reduce inventory below zero is automatically rejected.

### Example

| Operation     | Stock    |
| ------------- | -------- |
| Initial Stock | 5        |
| Sale (-3)     | 2        |
| Sale (-4)     | Rejected |
| Final Stock   | 2        |

If a violation occurs:

* Inventory remains unchanged
* HTTP `409 Conflict` is returned
* The failed attempt is stored in the audit log as `REJECTED`

---

# ⚙️ Technology Stack

| Technology      | Purpose              |
| --------------- | -------------------- |
| Java 21         | Programming Language |
| Spring Boot 3.x | Backend Framework    |
| Spring Data JPA | Persistence Layer    |
| H2 Database     | In-Memory Database   |
| Maven           | Build Tool           |
| Swagger/OpenAPI | API Documentation    |

---

# 📡 API Endpoints

## Products

| Method | Endpoint                   | Description                          |
| ------ | -------------------------- | ------------------------------------ |
| POST   | `/products`                | Create a product                     |
| GET    | `/products`                | List products (pagination supported) |
| GET    | `/products/{id}`           | Get product details                  |
| GET    | `/products/{id}/stock`     | Retrieve current stock               |
| POST   | `/products/{id}/movements` | Create stock movement                |
| GET    | `/products/{id}/movements` | View movement history                |
| DELETE | `/products/{id}`           | Soft delete product                  |

## Suppliers

| Method | Endpoint          | Description          |
| ------ | ----------------- | -------------------- |
| POST   | `/suppliers`      | Create supplier      |
| GET    | `/suppliers`      | List suppliers       |
| GET    | `/suppliers/{id}` | Get supplier details |
| DELETE | `/suppliers/{id}` | Soft delete supplier |

## Reports

| Method | Endpoint                    | Description                       |
| ------ | --------------------------- | --------------------------------- |
| GET    | `/reports/movement-summary` | Monthly inventory movement report |

---

# 🔑 Security

All protected endpoints require the following header:

```http
X-API-Key: demo-key-2026
```

---

# 🚀 Running the Application

## Prerequisites

* Java 21
* Maven

## Start the Server

```bash
./mvnw spring-boot:run
```

Application URL:

```text
http://localhost:8080
```

---

# 📖 Swagger Documentation

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

---

# 🗄️ H2 Database Console

H2 Console:

```text
http://localhost:8080/h2-console
```

Connection Settings:

```text
JDBC URL : jdbc:h2:mem:inventorydb
Username : Ivo
Password : Ivo2003Ivo
```

---

# 🔄 Concurrency Strategy

To prevent race conditions and maintain inventory consistency, the application uses:

```java
LockModeType.PESSIMISTIC_WRITE
```

inside transactional service methods.

### Workflow

1. Product row is locked.
2. Stock validation occurs.
3. Movement is recorded.
4. Stock is updated.
5. Transaction commits.

Concurrent requests targeting the same product must wait until the active transaction completes.

Rejected transactions are persisted as audit records before returning:

```http
409 Conflict
```

---

# 🧪 Testing with cURL

## Create Supplier

```bash
curl -X POST http://localhost:8080/suppliers \
-H "X-API-Key: demo-key-2026" \
-H "Content-Type: application/json" \
-d '{"name":"KLIG Automotive Wholesale"}'
```

## Create Product

```bash
curl -X POST http://localhost:8080/products \
-H "X-API-Key: demo-key-2026" \
-H "Content-Type: application/json" \
-d '{"name":"BMW AGM 95Ah Battery","sku":"BMW-AGM-95","price":180.00,"quantity":5,"supplierId":1}'
```

## Get Products

```bash
curl -X GET "http://localhost:8080/products?page=0&size=10" \
-H "X-API-Key: demo-key-2026"
```

## Create Stock Movement

```bash
curl -X POST http://localhost:8080/products/1/movements \
-H "X-API-Key: demo-key-2026" \
-H "Content-Type: application/json" \
-d '{"type":"SALE","quantity":-3,"reason":"Retail Counter Checkout"}'
```

## Generate Movement Report

```bash
curl -X GET http://localhost:8080/reports/movement-summary \
-H "X-API-Key: demo-key-2026"
```

## Soft Delete Product

```bash
curl -X DELETE http://localhost:8080/products/1 \
-H "X-API-Key: demo-key-2026"
```

---

# 🎓 Assignment Requirements Covered

* REST API Development
* CRUD Operations
* DTO Validation
* Exception Handling
* Pagination
* Soft Delete Architecture
* Authentication via API Key
* Transaction Management
* Concurrency Control
* Reporting Endpoint
* Swagger Documentation

---

## 👨‍💻 Academic Information

**Course:** Java Spring Boot Core Framework Competency Assessment 2026
**Institution:** UACS
**Assignment Topic:** #42 – Advanced Inventory Management API
**Difficulty Tier:** Challenging (+5% Bonus)
