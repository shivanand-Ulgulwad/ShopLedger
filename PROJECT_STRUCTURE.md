# Planned ShopLedger structure

- `common`: shared configuration, exceptions, logging and security utilities.
- `shop`: shop and tenant registration/management.
- `user`: owner and staff accounts, roles and management.
- `auth`: registration, login, JWT, refresh tokens and password management.
- `category`, `product`: product catalog.
- `inventory`: stock levels and adjustments.
- `billing`: invoices and billing operations.
- `payment`: payment records.
- `customer`, `supplier`: customer and supplier management.
- `report`: sales and business reports.
- `audit`: important business activity history.

Business modules use `controller`, `dto`, `entity`, `repository` and `service` packages where needed. Empty folders are retained with `.gitkeep`; they do not imply those features have been implemented.
