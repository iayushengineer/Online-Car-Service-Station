-- Car Service Station Database Schema

-- Drop tables if exists (reverse order due to foreign keys)
DROP TABLE IF EXISTS feedback;
DROP TABLE IF EXISTS question;
DROP TABLE IF EXISTS offer;
DROP TABLE IF EXISTS stock;
DROP TABLE IF EXISTS service_request;
DROP TABLE IF EXISTS service_package;
DROP TABLE IF EXISTS customer;
DROP TABLE IF EXISTS employee;
DROP TABLE IF EXISTS vendor;
DROP TABLE IF EXISTS admin;
DROP TABLE IF EXISTS users;

-- Create Users table (Unified Authentication)
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    user_type VARCHAR(20) NOT NULL,
    active INT DEFAULT 1 NOT NULL,
    -- ADDED: Refresh token columns for UserService
    refresh_token VARCHAR(512),
    refresh_token_expiry TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create Admin table
CREATE TABLE admin (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    name VARCHAR(45) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create Vendor table
CREATE TABLE vendor (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    name VARCHAR(45) NOT NULL,
    address VARCHAR(200),
    contact VARCHAR(30),
    latitude DOUBLE NULL,
    longitude DOUBLE NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create Employee table
CREATE TABLE employee (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    name VARCHAR(45) NOT NULL,
    birth_date DATE,
    contact VARCHAR(20),
    address VARCHAR(200),
    vendor_id INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (vendor_id) REFERENCES vendor(id) ON DELETE SET NULL
);

-- Create Customer table
CREATE TABLE customer (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    name VARCHAR(45) NOT NULL,
    birth_date DATE,
    contact VARCHAR(20),
    address VARCHAR(200),
    employee_id INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (employee_id) REFERENCES employee(id) ON DELETE SET NULL
);

-- Create Service Package table
CREATE TABLE service_package (
    package_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    package_name VARCHAR(100) NOT NULL,
    package_description VARCHAR(500),
    package_price DECIMAL(10,2) NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create Service Request table
CREATE TABLE service_request (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    package_id BIGINT,
    vehicle_type VARCHAR(45),
    vehicle_model VARCHAR(45),
    vehicle_brand VARCHAR(45),
    vehicle_reg_no VARCHAR(45),
    service_date DATE,
    out_date DATE,
    delivery_type VARCHAR(20),
    status VARCHAR(20) DEFAULT 'PENDING',
    labour_charges DECIMAL(10,2) DEFAULT 0.0,
    discount DECIMAL(10,2) DEFAULT 0.0,
    product_charges DECIMAL(10,2) DEFAULT 0.0,
    total DECIMAL(10,2) DEFAULT 0.0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customer(id) ON DELETE CASCADE,
    FOREIGN KEY (package_id) REFERENCES service_package(package_id) ON DELETE SET NULL
);

-- Create Stock table
CREATE TABLE stock (
    stock_id INT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    price DECIMAL(10,2) NOT NULL,
    quantity INT DEFAULT 0,
    category VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create Feedback table
CREATE TABLE feedback (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    feedback_message VARCHAR(500) NOT NULL,
    rating INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customer(id) ON DELETE CASCADE
);

-- Create Offer table
CREATE TABLE offer (
    offer_id INT AUTO_INCREMENT PRIMARY KEY,
    offer_name VARCHAR(100) NOT NULL,
    offer_description VARCHAR(500),
    offer_discount DECIMAL(5,2) NOT NULL,
    min_value DECIMAL(10,2) NOT NULL,
    valid_from DATE,
    valid_to DATE,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create Question table (FAQ)
CREATE TABLE question (
    question_id INT AUTO_INCREMENT PRIMARY KEY,
    question_message VARCHAR(500) NOT NULL,
    answer VARCHAR(1000),
    category VARCHAR(50),
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for performance
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_user_type ON users(user_type);
CREATE INDEX idx_service_request_customer ON service_request(customer_id);
CREATE INDEX idx_service_request_status ON service_request(status);
CREATE INDEX idx_customer_employee ON customer(employee_id);
CREATE INDEX idx_employee_vendor ON employee(vendor_id);

COMMIT;