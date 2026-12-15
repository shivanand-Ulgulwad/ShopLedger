CREATE TABLE inventory_movements (
    id BIGINT NOT NULL AUTO_INCREMENT,
    shop_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    movement_type VARCHAR(20) NOT NULL,
    quantity INT NOT NULL,
    reason VARCHAR(255),
    previous_stock INT NOT NULL,
    new_stock INT NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_inventory_movements PRIMARY KEY (id),

    CONSTRAINT fk_inventory_movements_shop
        FOREIGN KEY (shop_id) REFERENCES shops(id),

    CONSTRAINT fk_inventory_movements_product
        FOREIGN KEY (product_id) REFERENCES products(id)

) ENGINE=InnoDB;