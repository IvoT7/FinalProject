# 📦 Advanced Inventory Management API (Topic #42)

[![Spring Boot Version](https://img.shields.io/badge/Spring_Boot-3.x-green.svg)](https://spring.io/projects/spring-boot)
[![Java Version](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Tier](https://img.shields.io/badge/Assignment_Tier-Challenging_(%2B5%25_Bonus)-blue.svg)]()

An enterprise-grade warehouse inventory optimization backend designed to manage product catalogs, suppliers, and transactional inventory flows. The system tracks raw stock balances utilizing a high-performance, denormalized ledger architecture, exposing detailed statistical reporting matrices while prioritizing data consistency across distributed execution threads.

---

## 🔒 Business Invariant

> **The absolute system invariant:** The computed stock level for any unique SKU must never drop below zero—not even transiently, and not even under high-concurrency race conditions. Any transaction attempting to force inventory into a negative state is rejected, classified as a business violation, and logged.

### Concurrency Enforcement Strategy
To prevent classic `read-then-write` race conditions, this system employs explicit **Pessimistic Locking** (`LockModeType.PESSIMISTIC_WRITE`) integrated into isolated database transactions (`@Transactional`). When a movement request initiates, the system acquires an exclusive row-level database lock on the product record, forcing concurrent threads to queue. Furthermore, by utilizing `noRollbackFor = InsufficientStockException.class`, the application guarantees that whenever a transaction violates the invariant, the event state is safely stored in the audit log as `REJECTED` before a `409 Conflict` error code is dispatched to the client.

---

## 🚀 Local Deployment Setup

Ensure you are using a Java 21 compatible development kit. Build and run the self-contained server environment with a single command from your terminal:

```bash
./mvnw spring-boot:run

Once the application initialization sequence concludes, access your local graphical testing dashboards:

Interactive Swagger Interface: http://localhost:8080/swagger-ui.html

In-Memory H2 DB Workspace Console: http://localhost:8080/h2-console

JDBC URL: jdbc:h2:mem:inventorydb

User / Pass: Ivo / Ivo2003Ivo

🔑 Global Security Header
Every protected resource route requires authentication validation checks. You must append the following global key pair directly inside your client request collection headers:
X-API-Key: demo-key-2026

🛠️ Verification Command Compendium (cURL Examples)
1. Register a Global Supplier (Create)
curl -X POST http://localhost:8080/suppliers \
  -H "X-API-Key: demo-key-2026" \
  -H "Content-Type: application/json" \
  -d '{"name": "KLIG Automotive Wholesale"}'

2. Populate Product Inventory Ledger (Create)
curl -X POST http://localhost:8080/products \
  -H "X-API-Key: demo-key-2026" \
  -H "Content-Type: application/json" \
  -d '{"name": "BMW AGM 95Ah Battery", "sku": "BMW-AGM-95", "price": 180.00, "quantity": 5, "supplierId": 1}'

3. Read Active Catalog Index (Paginated Read)
curl -X GET "http://localhost:8080/products?page=0&size=10" \
  -H "X-API-Key: demo-key-2026"

4. Execute a Transactional Sale (Update Resource)
curl -X POST http://localhost:8080/products/1/movements \
  -H "X-API-Key: demo-key-2026" \
  -H "Content-Type: application/json" \
  -d '{"type": "SALE", "quantity": -3, "reason": "Retail Counter Checkout"}'

5. Isolate Historical System Metric Summary (Aggregated Report)
curl -X GET http://localhost:8080/reports/movement-summary \
  -H "X-API-Key: demo-key-2026"

6. Mark a Product Record for Deletion (Soft Delete)
curl -X DELETE http://localhost:8080/products/1 \
  -H "X-API-Key: demo-key-2026"

Method,Endpoint,Functional Context,Expected Status
POST,/products,Register a new unique inventory product,210 Created
GET,/products,Query active products (Supports filters/Pagination),200 OK
GET,/products/{id}/stock,Fetch real-time total stock level quantity,200 OK
POST,/products/{id}/movements,Append stock movement item (± adjustments),201 Created / 409
GET,/products/{id}/movements,Trace item ledger audit sheets (Paginated),200 OK
DELETE,/products/{id},Soft-delete a product from visible arrays,200 OK / 202
POST,/suppliers,Introduce a corporate distribution supplier,201 Created
GET,/reports/movement-summary,Monthly structural inventory distribution report,200 OK

Developed as part of the Java Spring Boot Core Framework Competency Assessment 2026 · UACS
