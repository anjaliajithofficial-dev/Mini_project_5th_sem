CREATE TABLE IF NOT EXISTS departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    code VARCHAR(20) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    department_id BIGINT NULL,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('GSSSR', 'IETW', 'DEPARTMENT') NOT NULL,
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES departments (id)
);

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    description TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_code VARCHAR(60) NOT NULL UNIQUE,
    item_name VARCHAR(180) NOT NULL,
    category_id BIGINT NOT NULL,
    quantity DECIMAL(12, 0) NOT NULL DEFAULT 0,
    unit VARCHAR(40) NOT NULL DEFAULT 'Nos',
    unit_price DECIMAL(12, 2) NOT NULL DEFAULT 0,
    minimum_stock DECIMAL(12, 0) NOT NULL DEFAULT 0,
    storage_location VARCHAR(160) NULL,
    description TEXT NULL,
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    archive_reason TEXT NULL,
    archived_by BIGINT NULL,
    archived_at DATETIME NULL,
    deletion_approval_status ENUM(
        'NOT_REQUESTED',
        'PENDING_GSSSR',
        'APPROVED_BY_GSSSR',
        'REJECTED_BY_GSSSR'
    ) NOT NULL DEFAULT 'NOT_REQUESTED',
    invoice_path VARCHAR(255) NULL,
    created_by BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL DEFAULT NULL,
    version BIGINT DEFAULT 0,
    FOREIGN KEY (category_id) REFERENCES categories (id)
);

CREATE TABLE IF NOT EXISTS requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_no VARCHAR(80) NOT NULL UNIQUE,
    department_id BIGINT NOT NULL,
    requested_by BIGINT NOT NULL,
    purpose TEXT NOT NULL,
    status ENUM(
        'PENDING_IETW',
        'CONSOLIDATED_BY_IETW',
        'CONSOLIDATED',
        'APPROVED_BY_GSSSR',
        'PARTIALLY_APPROVED_BY_GSSSR',
        'REJECTED_BY_GSSSR',
        'ISSUED',
        'PARTIALLY_ISSUED'
    ) NOT NULL DEFAULT 'PENDING_IETW',
    ietw_remarks TEXT NULL,
    ietw_processed_by BIGINT NULL,
    ietw_processed_at DATETIME NULL,
    gsssr_remarks TEXT NULL,
    gsssr_approved_by BIGINT NULL,
    gsssr_approved_at DATETIME NULL,
    admin_issued_by BIGINT NULL,
    admin_issued_at DATETIME NULL,
    is_consolidated BOOLEAN NOT NULL DEFAULT FALSE,
    consolidated_by BIGINT NULL,
    consolidated_at DATETIME NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES departments (id),
    FOREIGN KEY (requested_by) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS request_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    requested_quantity DECIMAL(12, 0) NOT NULL,
    justification TEXT NULL,
    ietw_recommended_qty DECIMAL(12, 0) NOT NULL DEFAULT 0,
    gsssr_approved_qty DECIMAL(12, 0) NOT NULL DEFAULT 0,
    issued_quantity DECIMAL(12, 0) NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (request_id) REFERENCES requests (id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES items (id)
);

CREATE TABLE IF NOT EXISTS request_sources (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    consolidated_id BIGINT NOT NULL,
    source_id BIGINT NOT NULL,
    FOREIGN KEY (consolidated_id) REFERENCES requests (id),
    FOREIGN KEY (source_id) REFERENCES requests (id)
);

CREATE TABLE IF NOT EXISTS stock_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_no VARCHAR(80) NOT NULL UNIQUE,
    item_id BIGINT NOT NULL,
    request_item_id BIGINT NULL,
    type ENUM(
        'INWARD',
        'OUTWARD',
        'RETURN',
        'ADJUSTMENT'
    ) NOT NULL,
    quantity DECIMAL(12, 0) NOT NULL,
    previous_quantity DECIMAL(12, 0) NOT NULL,
    new_quantity DECIMAL(12, 0) NOT NULL,
    remarks TEXT NULL,
    created_by BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (item_id) REFERENCES items (id)
);

CREATE TABLE IF NOT EXISTS stock_book (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_id BIGINT NOT NULL,
    transaction_type ENUM(
        'INWARD',
        'OUTWARD',
        'RETURN',
        'ADJUSTMENT'
    ) NOT NULL,
    inward_qty DECIMAL(12, 0) NOT NULL DEFAULT 0,
    outward_qty DECIMAL(12, 0) NOT NULL DEFAULT 0,
    balance_qty DECIMAL(12, 0) NOT NULL,
    remarks TEXT NULL,
    created_by BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (item_id) REFERENCES items (id)
);

CREATE TABLE IF NOT EXISTS department_inventory (
    department_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    quantity DECIMAL(12, 0) NOT NULL DEFAULT 0,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (department_id, item_id),
    FOREIGN KEY (department_id) REFERENCES departments (id),
    FOREIGN KEY (item_id) REFERENCES items (id)
);

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    title VARCHAR(160) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS activity_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    action VARCHAR(255) NOT NULL,
    ip_address VARCHAR(60) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS login_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    email VARCHAR(160) NOT NULL,
    success BOOLEAN NOT NULL DEFAULT FALSE,
    ip_address VARCHAR(60) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS import_export_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    operation VARCHAR(40) NOT NULL,
    file_name VARCHAR(255) NULL,
    details TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS pdf_export_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    report_type VARCHAR(80) NOT NULL,
    parameters TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS backup_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL,
    details TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Seed Data (Password is 'password')
INSERT IGNORE INTO departments (name, code)
VALUES (
        'Computer Science and Engineering',
        'CSE'
    ),
    ('Administration', 'ADMIN');

INSERT IGNORE INTO users (
        department_id,
        name,
        email,
    password_hash,
        role
    )
VALUES (
        NULL,
        'GSSSR Admin',
        'gsssr@college.test',
        '$2a$10$pzPy3XX7zXIj8sB4lx2BVefK9hHGmMPnMFqXlcuYWAA9OndlOeg4a',
        'GSSSR'
    ),
    (
        NULL,
        'IETW Admin',
        'ietw@college.test',
        '$2a$10$pzPy3XX7zXIj8sB4lx2BVefK9hHGmMPnMFqXlcuYWAA9OndlOeg4a',
        'IETW'
    ),
    (
        1,
        'CSE User',
        'cse@college.test',
        '$2a$10$pzPy3XX7zXIj8sB4lx2BVefK9hHGmMPnMFqXlcuYWAA9OndlOeg4a',
        'DEPARTMENT'
    );

