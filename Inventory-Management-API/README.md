# Inventory Management API

A Spring Boot REST API for managing warehouse inventory, suppliers, and stock movements. The system maintains accurate stock levels, records all inventory changes, and prevents negative stock quantities even under concurrent requests.

---

## Features

* Product management
* Supplier management
* Stock movement tracking
* Inventory audit trail
* Soft delete support
* API key authentication
* Pagination and filtering
* Global exception handling
* Swagger/OpenAPI documentation
* Concurrency-safe stock updates using pessimistic locking

---

## Business Rule

### Stock Cannot Become Negative

The system guarantees that a product's stock quantity can never fall below zero.

To enforce this rule:

* Stock updates are executed inside database transactions.
* Products are locked using `PESSIMISTIC_WRITE` locking.
* Concurrent requests for the same product are processed safely.
* Invalid movements are recorded as `REJECTED`.
* Valid movements are recorded as `APPROVED`.

Example:

| Action           | Stock    |
| ---------------- | -------- |
| Initial Quantity | 5        |
| Sale (-3)        | 2        |
| Sale (-4)        | Rejected |
| Final Quantity   | 2        |

When an operation would result in negative stock:

* HTTP `409 Conflict` is returned
* Product quantity remains unchanged
* Rejected movement is saved in the audit log

---

## Security

All endpoints require the following API key header:

```http
X-API-Key: demo-key-2026
```

---

## Technical Features

### Soft Delete

Products and suppliers are never permanently removed.

Deleted records receive a `deletedAt` timestamp and are automatically excluded from normal queries.

### Validation

Incoming requests are validated using:

* `@NotBlank`
* `@NotNull`
* `@Min`

### Exception Handling

Custom exceptions are handled through a centralized:

```java
@RestControllerAdvice
```

which returns consistent JSON error responses.

---

## API Endpoints

### Products

| Method | Endpoint                       | Description                |
| ------ | ------------------------------ | -------------------------- |
| POST   | `/products`                    | Create product             |
| GET    | `/products`                    | List products              |
| GET    | `/products/{id}`               | Get product details        |
| GET    | `/products/{id}/stock`         | Get current stock          |
| POST   | `/products/{id}/movements`     | Record stock movement      |
| GET    | `/products/{id}/movements`     | View movement history      |
| POST   | `/products/{id}/restock-alert` | Update low-stock threshold |
| DELETE | `/products/{id}`               | Soft delete product        |

### Suppliers

| Method | Endpoint          | Description          |
| ------ | ----------------- | -------------------- |
| POST   | `/suppliers`      | Create supplier      |
| GET    | `/suppliers`      | List suppliers       |
| GET    | `/suppliers/{id}` | Get supplier details |
| DELETE | `/suppliers/{id}` | Soft delete supplier |

### Reports

| Method | Endpoint                    | Description                        |
| ------ | --------------------------- | ---------------------------------- |
| GET    | `/reports/movement-summary` | Monthly inventory movement summary |

---

## Running the Application

### Prerequisites

* Java 17+
* Maven 3+

### Start the Application

```bash
./mvnw spring-boot:run
```

The application will start on:

```text
http://localhost:8080
```

---

## Swagger Documentation

After starting the application, open:

```text
http://localhost:8080/swagger-ui.html
```

to access the interactive API documentation.

---

## Example Requests

### Create Supplier

```bash
curl -X POST http://localhost:8080/suppliers \
-H "X-API-Key: demo-key-2026" \
-H "Content-Type: application/json" \
-d '{
  "name": "Global Battery Logistics Corp"
}'
```

### Create Product

```bash
curl -X POST http://localhost:8080/products \
-H "X-API-Key: demo-key-2026" \
-H "Content-Type: application/json" \
-d '{
  "name": "VARTA AGM Starter Battery",
  "sku": "VARTA-AGM-95AH",
  "price": 145.50,
  "quantity": 5,
  "supplierId": 1
}'
```

### Valid Stock Movement

```bash
curl -X POST http://localhost:8080/products/1/movements \
-H "X-API-Key: demo-key-2026" \
-H "Content-Type: application/json" \
-d '{
  "type": "SALE",
  "quantity": -3,
  "reason": "Retail Checkout"
}'
```

### Invalid Stock Movement

```bash
curl -X POST http://localhost:8080/products/1/movements \
-H "X-API-Key: demo-key-2026" \
-H "Content-Type: application/json" \
-d '{
  "type": "SALE",
  "quantity": -4,
  "reason": "Bulk Order Attempt"
}'
```

### Get Current Stock

```bash
curl -X GET http://localhost:8080/products/1/stock \
-H "X-API-Key: demo-key-2026"
```

### Low Stock Products

```bash
curl -X GET "http://localhost:8080/products?page=0&size=10&lowStock=true" \
-H "X-API-Key: demo-key-2026"
```

### Movement Summary Report

```bash
curl -X GET http://localhost:8080/reports/movement-summary \
-H "X-API-Key: demo-key-2026"
```

### Soft Delete Product

```bash
curl -X DELETE http://localhost:8080/products/1 \
-H "X-API-Key: demo-key-2026"
```

---

## Assignment Requirements Covered

* REST API design
* CRUD operations
* DTO validation
* Transaction management
* Concurrency control
* Exception handling
* Soft delete implementation
* API security
* Reporting endpoint
* Swagger/OpenAPI documentation
