-- V1: Create core tables

CREATE TABLE IF NOT EXISTS product (
    id                INT            NOT NULL AUTO_INCREMENT,
    name              VARCHAR(255)   NOT NULL,
    sku               VARCHAR(100)   NOT NULL,
    description       TEXT,
    price             DECIMAL(19, 2) NOT NULL,
    quantity_in_stock INT            NOT NULL DEFAULT 0,
    active            BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at        DATETIME(6)    NOT NULL,
    updated_at        DATETIME(6)    NOT NULL,

    PRIMARY KEY (id),
    CONSTRAINT uq_product_sku UNIQUE (sku)
);

CREATE TABLE IF NOT EXISTS customer (
    id           INT          NOT NULL AUTO_INCREMENT,
    name         VARCHAR(255) NOT NULL,
    email        VARCHAR(255) NOT NULL,
    phone_number VARCHAR(50),
    created_at   DATETIME(6)  NOT NULL,
    updated_at   DATETIME(6)  NOT NULL,

    PRIMARY KEY (id),
    CONSTRAINT uq_customer_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS orders (
    id           INT            NOT NULL AUTO_INCREMENT,
    order_number VARCHAR(50)    NOT NULL,
    customer_id  INT            NOT NULL,
    status       VARCHAR(20)    NOT NULL,
    total_amount DECIMAL(19, 2) NOT NULL,
    created_at   DATETIME(6)    NOT NULL,
    updated_at   DATETIME(6)    NOT NULL,

    PRIMARY KEY (id),
    CONSTRAINT uq_order_number    UNIQUE (order_number),
    CONSTRAINT fk_order_customer  FOREIGN KEY (customer_id) REFERENCES customer (id)
);

CREATE TABLE IF NOT EXISTS order_items (
    id         INT            NOT NULL AUTO_INCREMENT,
    order_id   INT            NOT NULL,
    product_id INT            NOT NULL,
    quantity   INT            NOT NULL,
    unit_price DECIMAL(19, 2) NOT NULL,
    subtotal   DECIMAL(19, 2) NOT NULL,

    PRIMARY KEY (id),
    CONSTRAINT fk_item_order   FOREIGN KEY (order_id)   REFERENCES orders  (id),
    CONSTRAINT fk_item_product FOREIGN KEY (product_id) REFERENCES product (id)
);
