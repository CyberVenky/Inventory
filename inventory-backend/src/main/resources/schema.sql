-- Basic tables for quick setup (subset). Use migrations in production (Flyway/Liquibase).
CREATE TABLE roles (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(50) NOT NULL UNIQUE,
    description NVARCHAR(255)
);

CREATE TABLE users (
    id INT IDENTITY(1,1) PRIMARY KEY,
    username NVARCHAR(100) NOT NULL UNIQUE,
    password NVARCHAR(255) NOT NULL,
    full_name NVARCHAR(200),
    email NVARCHAR(200),
    enabled BIT DEFAULT 1,
    created_at DATETIME2 DEFAULT SYSUTCDATETIME()
);

CREATE TABLE user_roles (
    user_id INT NOT NULL,
    role_id INT NOT NULL,
    PRIMARY KEY (user_id, role_id)
);

-- Indexes
CREATE INDEX idx_users_username ON users(username);

-- Products
CREATE TABLE products (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(200) NOT NULL,
    category NVARCHAR(100),
    sku NVARCHAR(100) UNIQUE,
    cost_price DECIMAL(18,4) DEFAULT 0.0,
    selling_price DECIMAL(18,4) DEFAULT 0.0,
    gst_percent DECIMAL(5,2) DEFAULT 0.0,
    stock_quantity INT DEFAULT 0,
    reorder_level INT DEFAULT 0,
    status NVARCHAR(20) DEFAULT 'ACTIVE',
    created_at DATETIME2 DEFAULT SYSUTCDATETIME()
);

CREATE TABLE stock_movements (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    product_id INT NOT NULL,
    movement_type NVARCHAR(20) NOT NULL,
    quantity INT NOT NULL,
    reference_type NVARCHAR(50),
    reference_id INT,
    notes NVARCHAR(500),
    performed_by INT,
    created_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE low_stock_alerts (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    product_id INT NOT NULL,
    stock_quantity INT,
    reorder_level INT,
    message NVARCHAR(500),
    acknowledged BIT DEFAULT 0,
    acknowledged_by INT NULL,
    acknowledged_at DATETIME2 NULL,
    created_at DATETIME2 DEFAULT SYSUTCDATETIME(),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- Invoices
CREATE TABLE invoices (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    invoice_number NVARCHAR(100) UNIQUE,
    invoice_date DATE,
    customer_id INT NULL,
    created_by INT NULL,
    subtotal DECIMAL(18,2) DEFAULT 0.0,
    total_gst DECIMAL(18,2) DEFAULT 0.0,
    discount_amount DECIMAL(18,2) DEFAULT 0.0,
    total_amount DECIMAL(18,2) DEFAULT 0.0,
    status NVARCHAR(30) DEFAULT 'OPEN',
    created_at DATETIME2 DEFAULT SYSUTCDATETIME()
);

-- Index for invoice_number
CREATE INDEX idx_invoices_number ON invoices(invoice_number);

CREATE TABLE invoice_items (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    invoice_id BIGINT NOT NULL,
    product_id INT,
    qty INT,
    unit_price DECIMAL(18,4),
    discount_percent DECIMAL(5,2),
    gst_percent DECIMAL(5,2),
    cgst_amount DECIMAL(18,2),
    sgst_amount DECIMAL(18,2),
    igst_amount DECIMAL(18,2),
    total_amount DECIMAL(18,2),
    FOREIGN KEY (invoice_id) REFERENCES invoices(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE refresh_tokens (
    id INT IDENTITY(1,1) PRIMARY KEY,
    token NVARCHAR(255) NOT NULL UNIQUE,
    user_id INT NOT NULL,
    expiry_date DATETIME2,
    FOREIGN KEY (user_id) REFERENCES users(id)
);