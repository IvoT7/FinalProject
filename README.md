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
