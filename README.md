# Inventory and Order Management REST API

A production-ready Spring Boot REST API for managing products, customers, sales orders, inventory stock levels, and generating business reports.

---

## 📋 Table of Contents
- [Project Overview](#-project-overview)
- [Technologies Used](#-technologies-used)
- [Architecture & Design](#-architecture--design)
- [Database Schema & Migrations](#-database-schema--migrations)
- [Getting Started](#-getting-started)
  - [Prerequisites](#prerequisites)
  - [Database Setup](#database-setup)
  - [Running Migrations & Application](#running-migrations--application)
  - [Running Automated Tests](#running-automated-tests)
- [API Documentation & Endpoints](#-api-documentation--endpoints)
  - [Product Endpoints](#1-product-endpoints)
  - [Customer Endpoints](#2-customer-endpoints)
  - [Order Endpoints](#3-order-endpoints)
  - [Reporting Endpoints](#4-reporting-endpoints)
  - [Swagger / OpenAPI UI](#swagger--openapi-ui)
- [Business Rules & Validation](#-business-rules--validation)
- [Global Error Handling](#-global-error-handling)
- [Assumptions](#-assumptions)

---

## 🌟 Project Overview

The **Inventory and Order Management API** facilitates end-to-end sales and inventory workflows:
1. **Product Management**: Create, update, filter, adjust stock (ADD / SUBTRACT), and deactivate products.
2. **Customer Registration**: Register customers with unique emails and maintain profile information.
3. **Transactional Order Lifecycle**: Process multi-item orders atomically, validate product availability/active status, calculate server-side totals, generate unique order numbers (`ORD-XXXXXXXX`), and transition order states (`PENDING` → `CONFIRMED` → `COMPLETED` or `CANCELLED`).
4. **Stock Control**: Atomic stock deduction on order placement, and automatic stock restoration upon order cancellation.
5. **Business Intelligence Reports**: Order summary metrics and low-stock alerts.

---

## 🛠 Technologies Used

- **Java**: 17+
- **Framework**: Spring Boot (Spring Web, Spring Data JPA, Spring Validation)
- **Database**: MySQL (Production/Dev), H2 in-memory (Automated Tests)
- **Database Migrations**: Flyway
- **API Documentation**: SpringDoc OpenAPI (Swagger UI)
- **Build Tool**: Apache Maven
- **Utilities**: Lombok, Jakarta Validation

---

## 🏗 Architecture & Design

The application follows a clean, layered architectural pattern:

```
src/main/java/com/bedan/Inventory/and/Order/management/API/
├── config/        # OpenAPI / Swagger configuration
├── controller/    # REST API endpoints (Delegates to Services, never touches Repos)
├── dto/
│   ├── request/   # Validated incoming payload DTOs
│   └── response/  # Outgoing API response DTOs
├── exception/     # Domain exceptions and @RestControllerAdvice GlobalExceptionHandler
├── mapper/        # Entity-DTO mapping components
├── model/         # JPA Entities (Product, Customer, Order, OrderItem, OrderStatus)
├── repo/          # Spring Data JPA repositories
├── service/       # Business logic and @Transactional boundaries
└── validation/    # Custom validation annotations and validators
```

---

## 🗄 Database Schema & Migrations

Database schema versioning is managed via **Flyway** under `src/main/resources/db/migration/`:
- **`V1__create_tables.sql`**: Creates `product`, `customer`, `orders`, and `order_item` tables with primary keys, unique constraints (SKU, Email, Order Number), foreign keys, and `DECIMAL(19, 2)` monetary precision.
- **`V2__add_indexes.sql`**: Indexes frequently queried fields (`product.active`, `product.name`, `orders.status`, `orders.customer_id`, etc.).

---

## 🚀 Getting Started

### Prerequisites
- **JDK 17** or higher installed (`java -version`)
- **Maven 3.8+** (or use the included `./mvnw` wrapper)
- **MySQL Server** (listening on port 3306)

### Database Setup
Create the MySQL database:
```sql
CREATE DATABASE inventory_db;
```

Update your credentials in `src/main/resources/application.properties` if different from default:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/inventory_db
spring.datasource.username=root
spring.datasource.password=your_password
```

### Running Migrations & Application
Flyway automatically executes pending migrations upon application startup.

To run the application:
```bash
# Using Maven wrapper
./mvnw spring-boot:run

# Windows CMD / PowerShell
.\mvnw.cmd spring-boot:run
```
The server will start on port `8080` (`http://localhost:8080`).

### Running Automated Tests
The test suite executes against an isolated, in-memory H2 database:
```bash
./mvnw test
```

---

## 📖 API Documentation & Endpoints

### 1. Product Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/products` | Create a new product |
| `GET` | `/api/products` | Get all products (supports `?active=true` and `?name=keyword`) |
| `GET` | `/api/products/{id}` | Get product by ID |
| `PUT` | `/api/products/{id}` | Update product details |
| `PATCH` | `/api/products/{id}/stock` | Adjust stock (`ADD` or `SUBTRACT`) |
| `PATCH` | `/api/products/{id}/deactivate` | Deactivate product |

#### Create Product Example
`POST /api/products`
```json
{
  "name": "Wireless Keyboard",
  "sku": "KEYBOARD-001",
  "description": "Compact wireless keyboard",
  "price": 3500.00,
  "quantityInStock": 20
}
```

#### Adjust Stock Example
`PATCH /api/products/1/stock`
```json
{
  "quantity": 10,
  "operation": "ADD"
}
```

---

### 2. Customer Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/customers` | Register a new customer |
| `GET` | `/api/customers` | Get all customers |
| `GET` | `/api/customers/{id}` | Get customer by ID |
| `PUT` | `/api/customers/{id}` | Update customer details |

#### Register Customer Example
`POST /api/customers`
```json
{
  "name": "Jane Doe",
  "email": "jane@example.com",
  "phoneNumber": "0712345678"
}
```

---

### 3. Order Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/orders` | Create an order (atomic, multi-item) |
| `GET` | `/api/orders` | Get all orders (supports `?status=PENDING` and `?customerId=1`) |
| `GET` | `/api/orders/{id}` | Get order details by ID |
| `PATCH` | `/api/orders/{id}/confirm` | Confirm a PENDING order |
| `PATCH` | `/api/orders/{id}/complete` | Complete a CONFIRMED order |
| `PATCH` | `/api/orders/{id}/cancel` | Cancel an order and restore inventory |

#### Create Order Request
`POST /api/orders`
```json
{
  "customerId": 1,
  "items": [
    {
      "productId": 1,
      "quantity": 2
    },
    {
      "productId": 2,
      "quantity": 1
    }
  ]
}
```

#### Order Response Structure
```json
{
  "id": 1,
  "orderNumber": "ORD-A1B2C3D4",
  "customer": {
    "id": 1,
    "name": "Jane Doe",
    "email": "jane@example.com",
    "phoneNumber": "0712345678"
  },
  "status": "PENDING",
  "totalAmount": 7500.00,
  "items": [
    {
      "id": 1,
      "productId": 1,
      "productName": "Wireless Keyboard",
      "productSku": "KEYBOARD-001",
      "quantity": 2,
      "unitPrice": 3500.00,
      "subtotal": 7000.00
    },
    {
      "id": 2,
      "productId": 2,
      "productName": "Mouse Pad",
      "productSku": "MOUSEPAD-001",
      "quantity": 1,
      "unitPrice": 500.00,
      "subtotal": 500.00
    }
  ],
  "createdAt": "2026-08-20T10:00:00",
  "updatedAt": "2026-08-20T10:00:00"
}
```

---

### 4. Reporting Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/reports/orders/summary` | Order count per status and total completed sales |
| `GET` | `/api/reports/products/low-stock?threshold=5` | Active products with stock &le; threshold |

#### Order Summary Response Example
`GET /api/reports/orders/summary`
```json
{
  "totalOrders": 20,
  "pendingOrders": 3,
  "confirmedOrders": 5,
  "completedOrders": 10,
  "cancelledOrders": 2,
  "totalCompletedSales": 175000.00
}
```

---

### Swagger / OpenAPI UI
Interactive documentation is available when running the application:
- **Swagger UI**: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- **OpenAPI JSON**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

---

## 🛡 Business Rules & Validation

1. **Monetary Precision**: All currency values use `BigDecimal` with 2 decimal places to prevent floating-point rounding errors.
2. **Order Placement Invariants**:
   - Customer must exist.
   - Products must exist and be `active`.
   - Product stock must be sufficient (`product.quantityInStock >= requestedQuantity`).
   - Duplicate product IDs in a single order request are prohibited (`@NoDuplicateProducts`).
   - Stock is immediately deducted inside the transaction.
   - Order total and item subtotals are calculated strictly on the server (`subtotal = unitPrice * quantity`).
3. **Order State Machine**:
   - `PENDING` &rarr; `CONFIRMED` or `CANCELLED`
   - `CONFIRMED` &rarr; `COMPLETED` or `CANCELLED`
   - `COMPLETED` orders are final (cannot be modified or cancelled).
   - `CANCELLED` orders are final and cannot transition to any other status.
   - Cancelling an order restores the items' quantities back into product inventory.
4. **Stock Operations**:
   - Stock can never be reduced below `0`.
   - Inactive products cannot be included in new orders.

---

## ⚠️ Global Error Handling

All client and server errors return a standard JSON structure:

```json
{
  "timestamp": "2026-08-20T14:00:00",
  "status": 409,
  "error": "Conflict",
  "message": "Insufficient stock for product KEYBOARD-001",
  "path": "/api/orders"
}
```

| HTTP Status | Triggered By |
|---|---|
| `400 Bad Request` | Bean Validation failures (`@Valid`), invalid payload format, malformed types |
| `404 Not Found` | Entity not found (`ResourceNotFoundException`) |
| `409 Conflict` | Duplicate SKU/Email, Insufficient stock, Invalid order status transition |
| `500 Internal Server Error` | Unhandled internal runtime errors |

---

## 📝 Assumptions

1. **Monetary Values**: Stored in standard currency units (e.g. KES / USD) with 2 decimal places (`DECIMAL(19, 2)`).
2. **Stock Adjustments**: Direct stock adjustments via `/api/products/{id}/stock` are intended for inventory replenishment and manual reconciliation.
3. **Soft Deactivation**: Products are deactivated (`active=false`) rather than hard deleted to preserve historical order records and reporting integrity.
