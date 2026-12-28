
CREATE TABLE customers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    shop_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    phone VARCHAR(15),
    email VARCHAR(150),
    address VARCHAR(500),
    city VARCHAR(100),
    state_code VARCHAR(2),
    state_name VARCHAR(100),
    pincode VARCHAR(10),
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_customers PRIMARY KEY (id),

    CONSTRAINT uk_customers_shop_phone
        UNIQUE (shop_id, phone),

    CONSTRAINT fk_customers_shop
        FOREIGN KEY (shop_id)
        REFERENCES shops(id),

    INDEX idx_customers_shop_name (shop_id, name)

) ENGINE=InnoDB;
