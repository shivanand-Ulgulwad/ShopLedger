
CREATE TABLE shop_tax_profiles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    shop_id BIGINT NOT NULL,
    gstin VARCHAR(15),
    state_code VARCHAR(2) NOT NULL,
    state_name VARCHAR(100) NOT NULL,
    registered BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_shop_tax_profiles
        PRIMARY KEY (id),

    CONSTRAINT uk_shop_tax_profiles_shop
        UNIQUE (shop_id),

    CONSTRAINT fk_shop_tax_profiles_shop
        FOREIGN KEY (shop_id)
        REFERENCES shops(id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;


CREATE TABLE product_tax_details (
    id BIGINT NOT NULL AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    hsn_code VARCHAR(20) NOT NULL,
    gst_rate DECIMAL(5,2) NOT NULL,

    CONSTRAINT pk_product_tax_details
        PRIMARY KEY (id),

    CONSTRAINT uk_product_tax_details_product
        UNIQUE (product_id),

    CONSTRAINT fk_product_tax_details_product
        FOREIGN KEY (product_id)
        REFERENCES products(id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_product_tax_details_gst_rate
        CHECK (gst_rate >= 0 AND gst_rate <= 100)
) ENGINE=InnoDB;
