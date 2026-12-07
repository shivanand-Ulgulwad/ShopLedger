🏪 ShopLedger — Multi-Tenant Shop Billing & Inventory Management System
A secure, multi-tenant Shop Billing and Inventory Management REST API built using Java 21, Spring Boot, Spring Security, Hibernate, and MySQL.

ShopLedger is designed to help small and medium-sized retail businesses manage their products, categories, inventory, suppliers, purchases, customers, billing, and business operations through a centralized backend application.

The system follows a Modular Monolith Architecture with JWT-based authentication, role-based access control (RBAC), and shop-level data isolation.

Project Status: 🚧 Actively Under Development
📖 Overview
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
Core Business Modules
Module	Description	Status
Authentication	Shop registration, login, JWT authentication	✅ Core implemented
Shop Management	Shop registration and shop information	🚧 Core registration flow implemented
User Management	Staff accounts and role management	🚧 Core staff creation implemented
Category Management	Shop-specific category CRUD, filtering and tenant isolation	✅ Implemented and tested
Product Management	Product entity, repository, DTOs and product creation service	🚧 In progress
Inventory Management	Stock ledger and stock adjustments	📋 Planned
Supplier Management	Supplier information and records	📋 Planned
Purchase Management	Purchase entries and stock receiving	📋 Planned
Customer Management	Customer profiles and account ledger	📋 Planned
Billing	GST invoices and bill processing	📋 Planned
Payment Management	Cash, UPI, card and credit payments	📋 Planned
Reports	Sales, inventory and profit reports	📋 Planned
Audit Logging	Tracking important business operations	📋 Planned


🚀 Implemented Features & Development Progress
🔐 1. Authentication & Security
Implemented secure authentication using Spring Security and JWT.
Implemented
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
Authentication APIs
Method	Endpoint	Description
POST	/api/v1/auth/register-shop	Register a new shop and owner
POST	/api/v1/auth/login	Authenticate user and generate JWT
GET	/api/v1/auth/me	Retrieve authenticated user information


JWT Authentication Flow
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
Planned Security Enhancements
- Refresh token authentication.
- Refresh token rotation.
- Hashed refresh token storage.
- Logout and token revocation.
- Password reset functionality.
- Staff invitation and account management.
- Method-level role authorization.
- Comprehensive security integration tests.
🏬 2. Multi-Tenant Architecture
ShopLedger follows a Shared Database, Shared Schema multi-tenant architecture.

Multiple shops share the same database, but each shop's business data is isolated using a shop_id relationship.
Architecture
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
        Customers               Customers
        Bills                   Bills
Implemented
- Shop entity and database table.
- User-to-shop relationship.
- Shop-specific user email uniqueness.
- Shop ID retrieval from the authenticated user's security context.
- Tenant-scoped category queries.
- Category ownership validation using shop ID.
- Shop association assigned by the backend rather than accepting shop ID from client requests.
- Current shop context is used by product creation; the client does not provide shopId.
Multi-Tenant Security Principle
The client cannot choose which shop's data to access by sending a shopId.

The backend retrieves the authenticated user's shop context and uses it to scope database operations.
Planned Enhancements
- Centralized tenant isolation strategy.
- Tenant isolation for all business modules.
- Cross-tenant integration testing.
- Protection against insecure direct object references (IDOR).
- Tenant isolation verification for read, update and delete operations.
👥 3. Role-Based Access Control (RBAC)
ShopLedger is designed with three primary user roles.
Role	Responsibilities
OWNER	Complete shop management and administrative access
MANAGER	Manage daily shop operations, excluding staff management and shop settings
CASHIER	Create bills and access permitted product and customer information


Planned Permission Structure
OWNER
- Manage shop settings.
- Manage staff and user roles.
- Manage products and categories.
- Manage inventory and purchases.
- Manage billing and customers.
- Access financial and business reports.
MANAGER
- Manage products and categories.
- Manage inventory and purchases.
- Manage customers and billing.
- Access permitted operational reports.
- Cannot manage staff or shop settings.
CASHIER
- View products and categories.
- View permitted customer information.
- Create bills.
- Process permitted payments.
- Cannot access purchase prices or profit reports.
- Cannot delete business records.
Role enforcement will be implemented using Spring Security and method-level authorization.

Status: OWNER, MANAGER and CASHIER roles are defined. Category create, update and deactivate operations are restricted to OWNER and MANAGER using method-level authorization. Comprehensive endpoint-level role testing remains pending.
🗂️ 4. Category Management
Implemented shop-specific category management with tenant-scoped database queries.
Implemented Features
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
- Active-only filtering and retrieval including inactive categories.
- DTO-based API responses.
- Transactional service methods.
- OWNER/MANAGER authorization for category write operations.
Category APIs
Method	Endpoint	Description
POST	/api/v1/categories	Create category
GET	/api/v1/categories	Retrieve paginated categories
GET	/api/v1/categories/{id}	Retrieve category by ID
PUT	/api/v1/categories/{id}	Update category
DELETE	/api/v1/categories/{id}	Deactivate category


Pagination & Sorting
Example:
GET /api/v1/categories?page=0&size=10&sortBy=name&direction=asc
Supported query parameters:
Parameter	Description	Default
page	Page number	0
size	Records per page	10
sortBy	Sorting field	name
direction	Sorting direction	asc


Allowed sorting fields currently include name, createdAt, and id.
Category Request Example
{
  "name": "Groceries",
  "description": "Daily grocery products"
}
Category Response Example
{
  "id": 1,
  "name": "Groceries",
  "description": "Daily grocery products",
  "active": true,
  "createdAt": "2026-11-30T11:30:24Z"
}
Testing & Remaining Enhancements
- Category service unit tests covering creation, duplicate detection, tenant isolation, updates, deactivation, pagination, sorting and active filtering.
- Category controller tests covering successful requests, validation failures, malformed requests, unsupported methods and error responses.
- Category repository integration tests using the test database.
- Category service integration tests using the real service and repositories.
- Product association validation is being implemented in the Product service.
- Further role-authorization and edge-case tests remain.
📦 5. Product Management
The Product module is currently under development. The initial domain model and product creation workflow have been implemented.
Implemented
- ProductEntity with shop and category relationships.
- Shop-scoped SKU uniqueness using the composite (shop_id, sku) constraint.
- Product name, description, SKU, barcode, purchase price, selling price and stock quantity fields.
- BigDecimal for monetary values.
- Lazy-loaded ManyToOne relationships to Shop and Category.
- Product repository methods for tenant-scoped lookup and case-insensitive SKU duplicate checks.
- Create and update request DTO definitions, plus a response DTO.
- Product service interface and implementation structure.
- Product creation uses the authenticated user's shop context.
- Product creation rejects duplicate SKUs within the current shop.
- Product creation only accepts an active category belonging to the current shop.
- Optional text fields are normalized before persistence.
- Product creation maps the saved entity to a response DTO.
Product Creation Unit Tests
The following Product service unit tests have been implemented and passed:
1. Successful product creation, including input normalization and response mapping.
2. Rejection when the SKU already exists in the current shop.
3. Rejection when the requested category does not belong to the current shop.
4. Rejection when the requested category is inactive.
These are Mockito-based unit tests. Repository behaviour against the database and controller/API behaviour will be covered separately.
Pending
- Product retrieval by ID.
- Paginated product listing and filtering.
- Product update and duplicate-SKU validation during update.
- Product deactivation.
- Product controller and REST endpoints.
- Product controller tests and database integration tests.
🧱 6. System Architecture
ShopLedger follows a Modular Monolith Architecture.

The application is maintained as a single Spring Boot application, organized into independent business modules.

Each module follows a layered architecture:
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
Architectural Principles
- Feature-based package organization.
- Separation of business logic and HTTP handling.
- DTO-based request and response design.
- Repository abstraction using Spring Data JPA.
- Transaction management at service level.
- Tenant-scoped database queries.
- Centralized exception handling.
- Database migrations using Flyway.
- No direct exposure of JPA entities through API responses.
Planned Package Structure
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
│   └── repository
│
├── user
│   ├── entity
│   └── repository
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
🛠️ 7. Technology Stack
Technology	Purpose
Java 21	Programming language
Spring Boot 3.5.7	Backend application framework
Spring Web	REST API development
Spring Security	Authentication and authorization
JWT (JJWT 0.12.6)	Token-based authentication
Spring Data JPA	Database access
Hibernate	ORM framework
MySQL 8	Relational database
Flyway	Database versioning and migrations
Jakarta Validation	Request validation
Lombok	Boilerplate reduction
Maven	Build and dependency management
Springdoc OpenAPI	API documentation
JUnit 5	Automated testing
Mockito	Unit testing and mocking
H2	Test database dependency


Planned Technology Additions
Technology	Planned Purpose
Redis	Caching and rate limiting
Testcontainers	MySQL integration testing
Docker	Application containerization
Docker Compose	Local multi-service environment
GitHub Actions	CI/CD automation
Micrometer	Application metrics
Spring Boot Actuator	Health and monitoring
OpenPDF	Invoice PDF generation
ShedLock	Distributed scheduled-job locking
Bucket4j	API rate limiting


🗄️ 8. Database Design & Migrations
ShopLedger uses MySQL with Spring Data JPA and Hibernate.

Database schema changes are managed through Flyway migrations.
Implemented Database Tables
Table / Entity	Purpose	Status
shops	Stores shop information	Implemented
users	Stores shop users and authentication details	Implemented
categories	Stores shop-specific product categories	Implemented
products	Stores shop products, category association, SKU, prices and stock quantity	Entity defined; module in progress


Database Design Principles
- Foreign key relationships.
- Unique constraints.
- Shop-level data isolation.
- Indexes for tenant-specific queries.
- UTC timestamp storage.
- Database schema versioning with Flyway.
Planned Database Tables
shops
users
refresh_tokens

categories
products  # Product entity defined; module in progress
product_batches

stock_movements

suppliers
purchases
purchase_items

customers
customer_ledger

bills
bill_items
invoice_counters

payments
sales_returns
sales_return_items

audit_logs
The final database schema will evolve as the business modules are implemented.
🧪 9. Testing & Quality Assurance
Testing is being incorporated incrementally during development.
Current Verification
- Application startup verification and Maven build checks.
- Shop registration, duplicate registration validation, login and JWT generation tested using Postman.
- JWT-protected endpoint verification.
- Category service unit tests covering core business rules and edge cases.
- Category controller tests covering endpoint behaviour, validation and error handling.
- Category repository integration tests against the test database.
- Category service integration tests using the real service and repositories.
- Category pagination, sorting, active-only filtering and tenant isolation verified.
- Product service unit tests: successful creation, duplicate SKU rejection, rejection of another shop's category, and rejection of an inactive category.
- Full test suite previously completed successfully after category testing; the four current Product creation tests have also passed individually.
Planned Automated Tests
Unit Testing
- Category service business logic and edge cases — implemented and passing.
- Product creation service scenarios — four tests implemented and passing.
- Additional product update, retrieval and deactivation tests — pending.
- Authentication, billing/GST and inventory calculations — further coverage pending.
Integration Testing
- Category repository integration tests — implemented and passing.
- Category service integration tests — implemented and passing.
- Category controller tests — implemented and passing.
- Further Spring Security authorization and tenant-isolation tests — pending.
- MySQL integration using Testcontainers, transaction rollback scenarios and concurrent billing/stock operations — planned.
Quality Goals
- At least 80% service-layer test coverage.
- JaCoCo coverage reports.
- Checkstyle and Spotless.
- Dependency vulnerability scanning.
⚙️ 10. Getting Started
Prerequisites
- Java 21
- Maven
- MySQL 8
- Git
Clone Repository
git clone https://github.com/shivanand-Ulgulwad/ShopLedger.git

cd ShopLedger
Configure Environment Variables
The application uses environment variables for database credentials and JWT configuration.

Configure the following variables in your environment:
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
JWT_SECRET=your_secure_base64_encoded_jwt_secret
Use .env.example as a reference for the required configuration.

Important: Never commit actual database credentials, JWT secrets, or other sensitive configuration values to GitHub.
Configure MySQL
Create a database:
CREATE DATABASE shopledger;
Configure the database connection using the environment variables expected by application.yml.
Run Application
mvn clean install
mvn spring-boot:run
Flyway manages database migrations during application startup.
📡 11. API Testing
Use Postman or another REST API client to test the endpoints.
Shop Registration
POST /api/v1/auth/register-shop
Content-Type: application/json
Register a shop with its owner information.
Login
POST /api/v1/auth/login
Content-Type: application/json
Authenticate using the registered user's credentials.
Authenticated User
GET /api/v1/auth/me
Authorization: Bearer <JWT_ACCESS_TOKEN>
Create Category
POST /api/v1/categories
Authorization: Bearer <JWT_ACCESS_TOKEN>
Content-Type: application/json
{
  "name": "Groceries",
  "description": "Daily grocery products"
}
Retrieve Categories
GET /api/v1/categories?page=0&size=10&sortBy=name&direction=asc
Authorization: Bearer <JWT_ACCESS_TOKEN>
📈 12. Development Roadmap
ShopLedger is being developed in phases to maintain code quality and architectural consistency.
Phase	Scope	Status
Phase 1	Project foundation, configuration, common infrastructure	🚧 Foundation established
Phase 2	Authentication, JWT and multi-tenancy	🚧 Core authentication implemented
Phase 3	Categories and product catalog	🚧 Category module tested; Product module in progress
Phase 4	Inventory, suppliers and purchasing	📋 Planned
Phase 5	Customers, billing, GST and payments	📋 Planned
Phase 6	Reports, audit and notifications	📋 Planned
Phase 7	Security hardening, testing, Docker and CI/CD	📋 Planned


Upcoming Development Tasks
1. Complete remaining Product service operations: retrieve, list, update and deactivate products.
2. Add Product service unit tests for missing shops, category validation, duplicate SKU on update, tenant isolation and other edge cases.
3. Build Product controller endpoints and controller tests.
4. Add Product repository and service integration tests.
5. Complete role-authorization testing and any remaining category security edge cases.
6. Implement inventory and stock movement ledger.
7. Develop supplier and purchase management.
8. Implement customer management.
9. Build transactional billing and GST calculations.
10. Implement payment processing, invoice generation, reports, auditing, monitoring and deployment automation.
🎯 13. Key Backend Engineering Concepts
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
- Concurrency control.
- Automated integration testing.
- Docker and CI/CD.
🔮 14. Future Enhancements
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
👨‍💻 Author
Shivanand Ulgulwad

GitHub: shivanand-Ulgulwad
ShopLedger is an actively developed backend engineering project focused on building a secure, maintainable, and production-oriented multi-tenant retail management system using Java and Spring Boot.
