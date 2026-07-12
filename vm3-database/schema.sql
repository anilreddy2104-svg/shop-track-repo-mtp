-- ============================================================
-- ShopTrack — MariaDB Schema  |  VM3: 192.168.1.30
-- Run: mysql -u root -p < schema.sql
-- ============================================================
CREATE DATABASE IF NOT EXISTS shoptrack CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'shopapp'@'192.168.1.20' IDENTIFIED BY 'SecurePass123';
GRANT SELECT, INSERT, UPDATE, DELETE ON shoptrack.* TO 'shopapp'@'192.168.1.20';
FLUSH PRIVILEGES;
USE shoptrack;

CREATE TABLE IF NOT EXISTS products (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    sku         VARCHAR(50)    NOT NULL UNIQUE,
    name        VARCHAR(200)   NOT NULL,
    category    VARCHAR(100),
    unit_price  DECIMAL(10,2)  NOT NULL,
    quantity    INT            NOT NULL DEFAULT 0,
    gst_rate    DECIMAL(5,2)   NOT NULL DEFAULT 18.00,
    created_at  TIMESTAMP      DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_sku (sku),
    INDEX idx_category (category)
);

CREATE TABLE IF NOT EXISTS stock_movements (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    product_id  INT            NOT NULL,
    type        ENUM('IN','OUT','ADJUSTMENT') NOT NULL,
    quantity    INT            NOT NULL,
    notes       VARCHAR(500),
    moved_at    TIMESTAMP      DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT,
    INDEX idx_product (product_id)
);

CREATE TABLE IF NOT EXISTS invoices (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    invoice_number  VARCHAR(50)   NOT NULL UNIQUE,
    customer_name   VARCHAR(200)  NOT NULL,
    customer_gstin  VARCHAR(20),
    subtotal        DECIMAL(10,2) NOT NULL,
    gst_amount      DECIMAL(10,2) NOT NULL,
    total_amount    DECIMAL(10,2) NOT NULL,
    pdf_path        VARCHAR(500),
    created_at      TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_invoice_number (invoice_number)
);

CREATE TABLE IF NOT EXISTS invoice_items (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    invoice_id  INT            NOT NULL,
    product_id  INT            NOT NULL,
    quantity    INT            NOT NULL,
    unit_price  DECIMAL(10,2)  NOT NULL,
    gst_rate    DECIMAL(5,2)   NOT NULL,
    line_total  DECIMAL(10,2)  NOT NULL,
    FOREIGN KEY (invoice_id) REFERENCES invoices(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT
);

-- Sample data
INSERT INTO products (sku, name, category, unit_price, quantity, gst_rate) VALUES
    ('SKU001', 'Wireless Keyboard',     'Electronics', 850.00,  50, 18.00),
    ('SKU002', 'USB Hub 4-port',        'Electronics', 450.00,   8, 18.00),
    ('SKU003', 'A4 Printer Paper Ream', 'Stationery',  350.00, 200, 12.00),
    ('SKU004', 'Ballpoint Pens Box',    'Stationery',  120.00,   5, 12.00),
    ('SKU005', 'HDMI Cable 2m',         'Electronics', 299.00,  35, 18.00),
    ('SKU006', 'Stapler Heavy Duty',    'Stationery',  450.00,  22, 12.00);
-- Verify: USE shoptrack; SHOW TABLES; SELECT * FROM products;
