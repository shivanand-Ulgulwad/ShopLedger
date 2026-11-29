
CREATE TABLE shops (
    id BIGINT NOT NULL AUTO_INCREMENT,
    shop_code VARCHAR(30) NOT NULL,
    name VARCHAR(150) NOT NULL,
    phone VARCHAR(20),
    address VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP(6) NOT NULL,

    CONSTRAINT pk_shops PRIMARY KEY (id),
    CONSTRAINT uk_shops_shop_code UNIQUE (shop_code)
);

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    shop_id BIGINT NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    failed_login_attempts INT NOT NULL DEFAULT 0,
    locked_until TIMESTAMP(6) NULL,
    created_at TIMESTAMP(6) NOT NULL,

    CONSTRAINT pk_users PRIMARY KEY (id),

    CONSTRAINT uk_users_shop_email
        UNIQUE (shop_id, email),

    CONSTRAINT fk_users_shop
        FOREIGN KEY (shop_id)
        REFERENCES shops (id),

    INDEX idx_users_shop_id (shop_id)
);
