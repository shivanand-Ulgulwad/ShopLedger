
-- 1. Invoices
CREATE TABLE invoices (
    id BIGINT NOT NULL AUTO_INCREMENT,
    shop_id BIGINT NOT NULL,
    invoice_number VARCHAR(50) NOT NULL,
    invoice_date DATE NOT NULL,

    subtotal DECIMAL(12, 2) NOT NULL,
    discount_amount DECIMAL(12, 2) NOT NULL,
    cgst_amount DECIMAL(12, 2) NOT NULL,
    sgst_amount DECIMAL(12, 2) NOT NULL,
    igst_amount DECIMAL(12, 2) NOT NULL,
    total_tax DECIMAL(12, 2) NOT NULL,
    grand_total DECIMAL(12, 2) NOT NULL,

    amount_paid DECIMAL(12, 2) NOT NULL,
    balance_due DECIMAL(12, 2) NOT NULL,

    invoice_status VARCHAR(20) NOT NULL,
    payment_status VARCHAR(20) NOT NULL,

    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_invoices PRIMARY KEY (id),

    CONSTRAINT uk_invoices_shop_invoice_number
        UNIQUE (shop_id, invoice_number),

    CONSTRAINT fk_invoices_shop
        FOREIGN KEY (shop_id) REFERENCES shops(id),

    INDEX idx_invoices_shop_date (shop_id, invoice_date)

) ENGINE=InnoDB;


-- 2. Invoice items
CREATE TABLE invoice_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    invoice_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,

    product_name VARCHAR(150) NOT NULL,
    sku VARCHAR(100) NOT NULL,
    hsn_code VARCHAR(20),

    quantity INT NOT NULL,
    unit_price DECIMAL(12, 2) NOT NULL,
    discount_amount DECIMAL(12, 2) NOT NULL,
    taxable_amount DECIMAL(12, 2) NOT NULL,
    gst_rate DECIMAL(5, 2) NOT NULL,

    cgst_amount DECIMAL(12, 2) NOT NULL,
    sgst_amount DECIMAL(12, 2) NOT NULL,
    igst_amount DECIMAL(12, 2) NOT NULL,
    total_amount DECIMAL(12, 2) NOT NULL,

    CONSTRAINT pk_invoice_items PRIMARY KEY (id),

    CONSTRAINT fk_invoice_items_invoice
        FOREIGN KEY (invoice_id) REFERENCES invoices(id),

    CONSTRAINT fk_invoice_items_product
        FOREIGN KEY (product_id) REFERENCES products(id),

    INDEX idx_invoice_items_invoice (invoice_id),
    INDEX idx_invoice_items_product (product_id)

) ENGINE=InnoDB;


-- 3. Payments
CREATE TABLE payments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    invoice_id BIGINT NOT NULL,

    amount DECIMAL(12, 2) NOT NULL,
    payment_method VARCHAR(30) NOT NULL,
    reference_number VARCHAR(100),
    notes VARCHAR(500),

    paid_at TIMESTAMP(6) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_payments PRIMARY KEY (id),

    CONSTRAINT fk_payments_invoice
        FOREIGN KEY (invoice_id) REFERENCES invoices(id),

    INDEX idx_payments_invoice (invoice_id),
    INDEX idx_payments_paid_at (paid_at)

) ENGINE=InnoDB;
