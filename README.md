# 🏪 ShopLedger — Multi-Tenant Shop Billing & Inventory Management System

A secure, multi-tenant Shop Billing and Inventory Management REST API built using **Java 21, Spring Boot, Spring Security, Hibernate, and MySQL**.

ShopLedger is designed to help small and medium-sized retail businesses manage their products, categories, inventory, suppliers, purchases, customers, billing, and business operations through a centralized backend application.

The system follows a **Modular Monolith Architecture** with JWT-based authentication, role-based access control (RBAC), and shop-level data isolation.

**Project Status:** 🚧 Actively Under Development

---

## 📖 Overview

ShopLedger aims to simulate a real-world retail shop management platform where multiple shops can use the same application while keeping their business data securely isolated.

The application is being developed with a focus on:

- Secure authentication and authorization.
- Multi-tenant database architecture.
- Shop-level data isolation.
- Inventory and stock movement tracking.
- GST-based billing and invoice management.
- Transactional business operations.
- Maintainable and modular backend architecture.
- Production-oriented development practices.

### Core Business Modules

| Module | Description | Status |
|---|---|---|
| Authentication | Shop registration, login, JWT authentication | ✅ Core implemented |
| Shop Management | Shop registration and shop information | 🚧 Core registration implemented |
| User Management | Staff accounts and role management | 🚧 Core staff endpoint implemented |
| Category Management | Shop-specific category CRUD | ✅ Implemented |
| Product Management | Product catalog, pricing, search and pagination | ✅ Implemented |
| Inventory Management | Stock IN, OUT, adjustments and movement history | ✅ Implemented |
| GST Configuration | Shop tax profiles and product tax details | 🚧 Entities, repositories and DTO validation implemented |
| Supplier Management | Supplier information and records | 📋 Planned |
| Purchase Management | Purchase entries and stock receiving | 📋 Planned |
| Customer Management | Customer profiles and account ledger | 📋 Planned |
| Billing | GST invoices and bill processing | 🚧 In development |
| Payment Management | Cash, UPI, card and credit payments | 📋 Planned |
| Reports | Sales, inventory and profit reports | 📋 Planned |
| Audit Logging | Tracking important business operations | 📋 Planned |

---

# 🚀 Implemented Features & Development Progress

## 🔐 1. Authentication & Security

Implemented secure authentication using Spring Security and JWT.

### Implemented

- Shop registration with an owner account.
- User login using email and password.
- JWT access token generation.
- JWT token validation.
- Custom JWT authentication filter.
- Stateless session management.
- BCrypt password hashing.
- Authenticated user retrieval.
- Current authenticated user access through Spring Security.
- Unauthorized request handling.
- Account activation validation.
- Shop activation validation.
- Failed login attempt tracking.
- Automatic account lockout after repeated failed login attempts.
- Login lockout duration of 15 minutes after five failed attempts.

### Authentication APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/auth/register-shop` | Register a new shop and owner |
| POST | `/api/v1/auth/login` | Authenticate user and generate JWT |
| GET | `/api/v1/auth/me` | Retrieve authenticated user information |

### JWT Authentication Flow

```text
Client
  |
  v
Shop Registration / Login
  |
  v
Spring Security
  |
  v
User Authentication
  |
  v
JWT Access Token Generation
  |
  v
Client Stores Token
  |
  v
Subsequent API Requests
  |
  v
JWT Authentication Filter
  |
  v
Validate Token & User
  |
  v
Security Context
  |
  v
Protected API Access
```

### Planned Security Enhancements

- Refresh token authentication.
- Refresh token rotation.
- Hashed refresh token storage.
- Logout and token revocation.
- Password reset functionality.
- Staff invitation and account management.
- Method-level role authorization.
- Comprehensive security integration tests.

---

## 🏬 2. Multi-Tenant Architecture

ShopLedger follows a **Shared Database, Shared Schema** multi-tenant architecture.

Multiple shops share the same database, but each shop's business data is isolated using a `shop_id` relationship.

### Architecture

```text
                 ShopLedger Application
                         |
             Spring Security + JWT
                         |
                 CurrentUserService
                         |
                  Authenticated User
                         |
                      Shop ID
                         |
             Tenant-Scoped Operations
                         |
                Shared MySQL Database
                         |
             +-----------+-----------+
             |                       |
          Shop A                  Shop B
             |                       |
       Categories              Categories
       Products                Products
       Inventory               Inventory
       Tax Details             Tax Details
       Customers               Customers
       Invoices                 Invoices
```

### Implemented

- Shop entity and database table.
- User-to-shop relationship.
- Shop-specific user email uniqueness.
- Shop ID retrieval from the authenticated user's security context.
- Tenant-scoped category queries.
- Category ownership validation using shop ID.
- Tenant-scoped product operations.
- Product ownership validation using shop ID.
- Tenant-scoped inventory operations.
- Product ownership verification before stock operations.
- Shop association assigned by the backend rather than accepting shop ID from client requests.
- Shop-specific tax profile association.
- Product tax detail association with product ownership.

### Multi-Tenant Security Principle

The client cannot choose which shop's data to access by sending a `shopId`.

The backend retrieves the authenticated user's shop context and uses it to scope database operations.

### Planned Enhancements

- Centralized tenant isolation strategy.
- Tenant isolation verification across all business modules.
- Cross-tenant integration testing.
- Protection against insecure direct object references (IDOR).
- Tenant isolation verification for read, update and delete operations.

---

## 👥 3. Role-Based Access Control (RBAC)

ShopLedger is designed with three primary user roles.

| Role | Responsibilities |
|---|---|
| OWNER | Complete shop management and administrative access |
| MANAGER | Manage daily shop operations, excluding staff management and shop settings |
| CASHIER | Create bills and access permitted product and customer information |

### Planned Permission Structure

**OWNER**
- Manage shop settings.
- Manage staff and user roles.
- Manage products and categories.
- Manage inventory and purchases.
- Manage billing and customers.
- Access financial and business reports.

**MANAGER**
- Manage products and categories.
- Manage inventory and purchases.
- Manage customers and billing.
- Access permitted operational reports.
- Cannot manage staff or shop settings.

**CASHIER**
- View products and categories.
- View permitted customer information.
- Create bills.
- Process permitted payments.
- Cannot access purchase prices or profit reports.
- Cannot delete business records.

Role enforcement is implemented using Spring Security and method-level authorization for protected operations.

**Status:** Role definitions are implemented. Inventory endpoint role restrictions have been implemented and tested. Complete endpoint-level authorization across all modules remains in progress.

---

## 🗂️ 4. Category Management

Implemented shop-specific category management with tenant-scoped database queries.

### Implemented Features

- Create categories.
- Retrieve all categories.
- Retrieve category by ID.
- Update category.
- Soft deactivation of categories.
- Category name validation.
- Duplicate category prevention within a shop.
- Case-insensitive duplicate checking.
- Shop-specific category association.
- Paginated category retrieval.
- Sorting support.
- DTO-based API responses.
- Transactional service methods.
- Category controller and service tests.

### Category APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/categories` | Create category |
| GET | `/api/v1/categories` | Retrieve paginated categories |
| GET | `/api/v1/categories/{id}` | Retrieve category by ID |
| PUT | `/api/v1/categories/{id}` | Update category |
| DELETE | `/api/v1/categories/{id}` | Deactivate category |

### Pagination & Sorting

Example:

```http
GET /api/v1/categories?page=0&size=10&sortBy=name&direction=asc
```

Supported query parameters:

| Parameter | Description | Default |
|---|---|---|
| page | Page number | 0 |
| size | Records per page | 10 |
| sortBy | Sorting field | name |
| direction | Sorting direction | asc |

Allowed sorting fields currently include `name`, `createdAt`, and `id`.

### Category Request Example

```json
{
  "name": "Groceries",
  "description": "Daily grocery products"
}
```

### Category Response Example

```json
{
  "id": 1,
  "name": "Groceries",
  "description": "Daily grocery products",
  "active": true,
  "createdAt": "2026-11-30T11:30:24Z"
}
```

### Remaining Enhancements

- Active/inactive category filtering.
- Complete role-based endpoint authorization.
- Cross-tenant integration tests.
- Product association validation.
- Additional validation and edge-case tests.

---

## 📦 5. Product Management

Implemented shop-specific product management with tenant-scoped database operations.

### Implemented Features

- Create products.
- Retrieve products by ID.
- Update product details.
- Soft deactivation of products.
- Product SKU validation.
- Duplicate SKU prevention within a shop.
- Case-insensitive SKU duplicate checking.
- Product-to-category association.
- Shop-specific product association.
- Category ownership validation.
- Purchase price and selling price using `BigDecimal`.
- Initial stock quantity management.
- Active/inactive product handling.
- Paginated product retrieval.
- Product search.
- DTO-based API responses.
- Transactional service methods.
- Product repository, service and controller tests.

### Product Management Design

- Product records are associated with a shop.
- Product categories are associated with the same shop.
- SKU uniqueness is enforced within a shop.
- Product queries are scoped using the authenticated user's shop ID.
- Product deactivation uses soft deletion rather than physically removing records.
- Product stock quantity is maintained as the current stock balance.

### Product APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/products` | Create product |
| GET | `/api/v1/products` | Retrieve paginated products |
| GET | `/api/v1/products/{id}` | Retrieve product by ID |
| PUT | `/api/v1/products/{id}` | Update product |
| DELETE | `/api/v1/products/{id}` | Deactivate product |

### Remaining Enhancements

- Product filtering enhancements.
- Additional product-related validation.
- Complete role-based authorization.
- Product tax configuration API.
- Cross-tenant integration testing.

---

## 📊 6. Inventory Management

Implemented inventory management with stock movement tracking and transactional stock operations.

### Implemented Features

- Stock IN operations.
- Stock OUT operations.
- Stock adjustment operations.
- Product stock quantity updates.
- Previous and new stock balance tracking.
- Inventory movement history.
- Movement type tracking.
- Movement reason tracking.
- Shop-specific inventory operations.
- Product ownership validation.
- Insufficient stock validation.
- Inactive product validation.
- Transactional inventory operations.
- Pessimistic locking for product stock updates.
- Role-based access restrictions.
- Inventory controller, service and repository tests.

### Inventory Movement Types

| Movement Type | Description |
|---|---|
| IN | Adds stock to the product |
| OUT | Removes stock from the product |
| ADJUSTMENT | Sets the stock to a specified quantity |

### Inventory Design

ShopLedger maintains the current stock balance in the product record.

The `inventory_movements` table stores the history of stock changes.

Each inventory movement records:

- Shop.
- Product.
- Movement type.
- Quantity.
- Previous stock.
- New stock.
- Reason.
- Creation timestamp.

This approach maintains a stock movement audit history without introducing a separate inventory balance table.

### Inventory APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/inventory/stock-in` | Add stock |
| POST | `/api/v1/inventory/stock-out` | Remove stock |
| POST | `/api/v1/inventory/adjust` | Adjust stock quantity |
| GET | `/api/v1/inventory/products/{productId}/history` | Retrieve product stock movement history |

### Inventory Security

- OWNER and MANAGER can perform stock IN, OUT and adjustment operations.
- OWNER, MANAGER and CASHIER can access permitted stock movement history.
- Product ownership is verified against the authenticated user's shop.
- Stock operations use pessimistic locking to protect against concurrent updates.
- Insufficient stock and inactive products are rejected.

### Remaining Enhancements

- Integration with purchase management.
- Automatic stock deduction during billing.
- Stock alerts and low-stock notifications.
- Inventory reports.
- Advanced stock reconciliation.

---

## 🧾 7. GST Tax Configuration

Implemented the initial GST tax configuration foundation for shop and product tax information.

### Implemented Features

- Shop tax profile entity.
- Product tax detail entity.
- Shop-specific tax profile association.
- Product-specific tax detail association.
- GSTIN field for registered shops.
- Shop state code and state name.
- Shop GST registration status.
- Product HSN code.
- Product GST rate using `BigDecimal`.
- Unique shop tax profile per shop.
- Unique product tax detail per product.
- Database-level GST rate range constraint.
- Tenant-scoped product tax repository query.
- Shop tax profile repository query.
- Request DTO validation.
- Custom shop tax profile validation.
- GSTIN structural format validation.
- State code validation.
- GST rate range and decimal precision validation.

### GST Configuration Entities

| Entity | Purpose |
|---|---|
| ShopTaxProfileEntity | Stores shop GST registration and state information |
| ProductTaxDetailEntity | Stores product HSN code and GST rate |

### Validation Rules

**Shop Tax Profile**
- State code is required and must contain exactly two digits.
- State name is required and cannot exceed 100 characters.
- Registration status is required.
- GSTIN is required for registered shops.
- GSTIN format is validated for registered shops.

**Product Tax Details**
- Product ID is required and must be positive.
- HSN code is required and cannot exceed 20 characters.
- GST rate is required.
- GST rate must be between `0.00` and `100.00`.
- GST rate supports a maximum of two decimal places.

### Database Design

The tax configuration is maintained separately from the existing shop and product entities.

- Each shop can have one tax profile.
- Each product can have one tax detail record.
- Tax information is associated through foreign keys.
- Historical invoice tax information will be stored separately when billing is implemented.

### Current Status

Shop and product tax entities, repositories, Flyway migration and request DTO validation are implemented.

Shop tax profile and product tax detail controllers, services and complete API workflows are still pending.

---

# 🧱 8. System Architecture

ShopLedger follows a **Modular Monolith Architecture**.

The application is maintained as a single Spring Boot application, organized into independent business modules.

Each module follows a layered architecture:

```text
            REST API Request
                   |
                   v
            Controller Layer
                   |
                   v
             Service Layer
                   |
                   v
            Repository Layer
                   |
                   v
            Hibernate / JPA
                   |
                   v
              MySQL Database
```

### Architectural Principles

- Feature-based package organization.
- Separation of business logic and HTTP handling.
- DTO-based request and response design.
- Repository abstraction using Spring Data JPA.
- Transaction management at service level.
- Tenant-scoped database queries.
- Centralized exception handling.
- Database migrations using Flyway.
- No direct exposure of JPA entities through API responses.
- Pessimistic locking for critical stock operations.
- Database constraints for data integrity.

### Package Structure

```text
com.shopledger
│
├── auth
│   ├── controller
│   ├── dto
│   ├── service
│   └── security
│
├── shop
│   ├── entity
│   ├── dto
│   ├── repository
│   └── validation
│
├── user
│   ├── entity
│   ├── repository
│   └── service
│
├── category
│   ├── controller
│   ├── dto
│   ├── entity
│   ├── repository
│   └── service
│
├── product
│   ├── controller
│   ├── dto
│   ├── entity
│   ├── repository
│   └── service
│
├── inventory
│   ├── controller
│   ├── dto
│   ├── entity
│   ├── repository
│   └── service
│
├── supplier
├── purchase
├── customer
├── billing
├── payment
├── report
├── notification
├── audit
│
└── common
    ├── config
    ├── exception
    ├── validation
    └── security
```

---

# 🛠️ 9. Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 3.5.7 | Backend application framework |
| Spring Web | REST API development |
| Spring Security | Authentication and authorization |
| JWT (JJWT 0.12.6) | Token-based authentication |
| Spring Data JPA | Database access |
| Hibernate | ORM framework |
| MySQL 8 | Relational database |
| Flyway | Database versioning and migrations |
| Jakarta Validation | Request validation |
| Lombok | Boilerplate reduction |
| Maven | Build and dependency management |
| Springdoc OpenAPI | API documentation |
| JUnit 5 | Automated testing |
| Mockito | Unit testing and mocking |
| H2 | Test database dependency |

### Planned Technology Additions

| Technology | Planned Purpose |
|---|---|
| Redis | Caching and rate limiting |
| Testcontainers | MySQL integration testing |
| Docker | Application containerization |
| Docker Compose | Local multi-service environment |
| GitHub Actions | CI/CD automation |
| Micrometer | Application metrics |
| Spring Boot Actuator | Health and monitoring |
| OpenPDF | Invoice PDF generation |
| ShedLock | Distributed scheduled-job locking |
| Bucket4j | API rate limiting |

---

# 🗄️ 10. Database Design & Migrations

ShopLedger uses MySQL with Spring Data JPA and Hibernate.

Database schema changes are managed through Flyway migrations.

### Implemented Database Tables

| Table | Purpose |
|---|---|
| shops | Stores shop information |
| users | Stores shop users and authentication details |
| categories | Stores shop-specific product categories |
| products | Stores product information, pricing and stock quantity |
| inventory_movements | Stores stock movement history |
| shop_tax_profiles | Stores shop GST registration and state information |
| product_tax_details | Stores product HSN codes and GST rates |

### Database Design Principles

- Foreign key relationships.
- Unique constraints.
- Shop-level data isolation.
- Indexes for tenant-specific queries.
- UTC timestamp storage.
- Database schema versioning with Flyway.
- Database-level data integrity constraints.
- Restricted deletion for important business relationships.
- Decimal precision for financial and tax-related values.

### Planned Database Tables

```text
shops
users
refresh_tokens

categories
products
product_batches

inventory_movements

shop_tax_profiles
product_tax_details

suppliers
purchases
purchase_items

customers
customer_ledger

invoices
invoice_items
invoice_counters

payments
sales_returns
sales_return_items

audit_logs
```

The final database schema will evolve as the business modules are implemented.

---

# 🧪 11. Testing & Quality Assurance

Testing is being incorporated incrementally during development.

### Current Verification

- Application startup verification.
- Maven compilation checks.
- Shop registration tested using Postman.
- Duplicate shop registration validation.
- Login and JWT generation tested.
- JWT-protected endpoint verification.
- Category creation and retrieval.
- Category update and deactivation.
- Pagination and sorting verification.
- Product creation, update and retrieval.
- Product deactivation.
- Product search and pagination.
- Product SKU validation.
- Product repository integration tests using MySQL.
- Inventory stock IN, OUT and adjustment tests.
- Inventory movement history tests.
- Inventory role authorization tests.
- Inventory repository integration tests.
- Shop tax profile DTO validation tests.
- Product tax detail DTO validation tests.
- GSTIN and state code validation tests.
- GST rate range and decimal precision validation tests.

### Automated Testing Progress

**Unit Testing**
- Category service and controller tests.
- Product service and controller tests.
- Inventory service and controller tests.
- Request DTO validation tests.
- Custom shop tax profile validation tests.

**Integration Testing**
- Product repository tests using MySQL.
- Inventory repository tests using MySQL.
- Tenant-scoped repository query verification.
- Spring Security endpoint testing.

**Current Test Coverage Highlights**
- Product service tests: 100% coverage reported.
- Inventory service tests: 100% coverage reported.
- Inventory controller tests: completed.
- Shop tax profile validation: 17 tests passing.
- Product tax detail request validation: 18 tests passing.

### Planned Automated Tests

**Unit Testing**
- Authentication workflows.
- Billing and GST calculations.
- Payment processing.
- Invoice number generation.
- Purchase and supplier workflows.

**Integration Testing**
- Controller endpoint testing for remaining modules.
- MySQL integration using Testcontainers.
- Tenant isolation.
- Transaction rollback.
- Concurrent billing and stock operations.
- GST calculation and invoice persistence.

### Quality Goals

- At least 80% service-layer test coverage.
- JaCoCo coverage reports.
- Checkstyle and Spotless.
- Dependency vulnerability scanning.

---

# ⚙️ 12. Getting Started

### Prerequisites

- Java 21
- Maven
- MySQL 8
- Git

### Clone Repository

```bash
git clone https://github.com/shivanand-Ulgulwad/ShopLedger.git

cd ShopLedger
```

### Configure Environment Variables

The application uses environment variables for database credentials and JWT configuration.

Configure the following variables in your environment:

```properties
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
JWT_SECRET=your_secure_base64_encoded_jwt_secret
```

Use `.env.example` as a reference for the required configuration.

**Important:** Never commit actual database credentials, JWT secrets, or other sensitive configuration values to GitHub.

### Configure MySQL

Create a database:

```sql
CREATE DATABASE shopledger;
```

Configure the database connection using the environment variables expected by `application.yml`.

### Run Application

```bash
mvn clean install
```

```bash
mvn spring-boot:run
```

Flyway manages database migrations during application startup.

---

# 📡 13. API Testing

Use Postman or another REST API client to test the endpoints.

### Shop Registration

```http
POST /api/v1/auth/register-shop
Content-Type: application/json
```

Register a shop with its owner information.

### Login

```http
POST /api/v1/auth/login
Content-Type: application/json
```

Authenticate using the registered user's credentials.

### Authenticated User

```http
GET /api/v1/auth/me
Authorization: Bearer <JWT_ACCESS_TOKEN>
```

### Create Category

```http
POST /api/v1/categories
Authorization: Bearer <JWT_ACCESS_TOKEN>
Content-Type: application/json
```

```json
{
  "name": "Groceries",
  "description": "Daily grocery products"
}
```

### Retrieve Categories

```http
GET /api/v1/categories?page=0&size=10&sortBy=name&direction=asc
Authorization: Bearer <JWT_ACCESS_TOKEN>
```

### Inventory Stock IN

```http
POST /api/v1/inventory/stock-in
Authorization: Bearer <JWT_ACCESS_TOKEN>
Content-Type: application/json
```

### Inventory Stock OUT

```http
POST /api/v1/inventory/stock-out
Authorization: Bearer <JWT_ACCESS_TOKEN>
Content-Type: application/json
```

### Inventory Stock Adjustment

```http
POST /api/v1/inventory/adjust
Authorization: Bearer <JWT_ACCESS_TOKEN>
Content-Type: application/json
```

### Retrieve Inventory Movement History

```http
GET /api/v1/inventory/products/{productId}/history
Authorization: Bearer <JWT_ACCESS_TOKEN>
```

---

# 📈 14. Development Roadmap

ShopLedger is being developed in phases to maintain code quality and architectural consistency.

| Phase | Scope | Status |
|---|---|---|
| Phase 1 | Project foundation, configuration, common infrastructure | 🚧 Foundation established |
| Phase 2 | Authentication, JWT and multi-tenancy | 🚧 Core authentication implemented |
| Phase 3 | Categories and product catalog | ✅ Core category and product functionality implemented |
| Phase 4 | Inventory, suppliers and purchasing | 🚧 Inventory implemented; suppliers and purchases pending |
| Phase 5 | Customers, billing, GST and payments | 🚧 GST configuration foundation implemented; billing in development |
| Phase 6 | Reports, audit and notifications | 📋 Planned |
| Phase 7 | Security hardening, testing, Docker and CI/CD | 📋 Planned |

### Upcoming Development Tasks

1. Complete category active/inactive filtering and remaining authorization tests.
2. Complete remaining product enhancements and authorization tests.
3. Build product tax configuration APIs and service layer.
4. Build shop tax profile APIs and service layer.
5. Complete repository tests for GST configuration.
6. Implement supplier management.
7. Develop purchase management and stock receiving.
8. Implement customer management.
9. Build transactional billing and GST calculations.
10. Implement payment processing and invoice generation.
11. Integrate billing with inventory stock deduction.
12. Add reports, auditing, monitoring and deployment automation.

---

# 🎯 15. Key Backend Engineering Concepts

ShopLedger is intended to demonstrate practical backend engineering concepts, including:

- Modular Monolith Architecture.
- RESTful API design.
- JWT authentication.
- Spring Security.
- Role-Based Access Control.
- Multi-Tenant Architecture.
- Tenant Data Isolation.
- Spring Data JPA and Hibernate.
- DTO-based API design.
- Database migrations using Flyway.
- Transaction management.
- Pagination and sorting.
- Data validation.
- Global exception handling.
- Inventory ledger design.
- GST and financial calculations.
- BigDecimal precision handling.
- Pessimistic locking and concurrency control.
- Automated unit and integration testing.

---

# 🔮 16. Future Enhancements

The following improvements are part of the longer-term roadmap:

- Refresh token rotation and revocation.
- Redis caching and distributed rate limiting.
- PDF invoice and thermal receipt generation.
- CSV import and export.
- Email notifications.
- Advanced sales and inventory analytics.
- Expiry and low-stock alerts.
- Docker-based deployment.
- GitHub Actions CI/CD pipeline.
- Prometheus monitoring and structured logging.
- Performance optimization and database indexing.
- MySQL Testcontainers integration testing.
- Automated GST and billing calculation testing.

---

# 👨‍💻 Author

**Shivanand Ulgulwad**

GitHub: [shivanand-Ulgulwad](https://github.com/shivanand-Ulgulwad)

---

*ShopLedger is an actively developed backend engineering project focused on building a secure, maintainable, and production-oriented multi-tenant retail management system using Java and Spring Boot.*
