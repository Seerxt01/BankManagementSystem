-- ============================================
-- Bank Management System - Database Schema
-- ============================================

CREATE DATABASE IF NOT EXISTS bank_management_system;
USE bank_management_system;

DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS accounts;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS admins;

-- Admins / Employees who log into the system
CREATE TABLE admins (
    admin_id   INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50) NOT NULL UNIQUE,
    password   VARCHAR(64) NOT NULL,   -- SHA-256 hash, 64 hex chars
    role       ENUM('ADMIN', 'EMPLOYEE') NOT NULL DEFAULT 'EMPLOYEE'
);

-- Bank customers
CREATE TABLE customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(100) UNIQUE,
    phone       VARCHAR(15),
    address     VARCHAR(150)
);

-- Bank accounts, each linked to a customer
CREATE TABLE accounts (
    account_number INT AUTO_INCREMENT PRIMARY KEY,
    customer_id     INT NOT NULL,
    account_type    ENUM('SAVINGS', 'CURRENT') NOT NULL DEFAULT 'SAVINGS',
    balance         DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    status          ENUM('ACTIVE', 'CLOSED') NOT NULL DEFAULT 'ACTIVE',
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE
);

-- Transaction history per account
CREATE TABLE transactions (
    transaction_id   INT AUTO_INCREMENT PRIMARY KEY,
    account_number   INT NOT NULL,
    type             ENUM('DEPOSIT', 'WITHDRAW', 'TRANSFER_IN', 'TRANSFER_OUT') NOT NULL,
    amount           DECIMAL(15, 2) NOT NULL,
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    remarks          VARCHAR(150),
    FOREIGN KEY (account_number) REFERENCES accounts(account_number) ON DELETE CASCADE
);

-- ============================================
-- Seed Data
-- ============================================

-- Default login credentials:
--   admin    / admin123     (role: ADMIN)
--   employee / employee123  (role: EMPLOYEE)
-- Passwords below are SHA-256 hashes of the plain text above.
INSERT INTO admins (username, password, role) VALUES
('admin',    '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN'),
('employee', '5b2f8e27e2e5b4081c03ce70b288c87bd1263140cbd1bd9ae078123509b7caff', 'EMPLOYEE');

INSERT INTO customers (name, email, phone, address) VALUES
('Manseerat Kaur', 'manseerat@example.com', '9876543210', 'Amritsar, Punjab'),
('Ravi Sharma', 'ravi.sharma@example.com', '9876501234', 'Delhi'),
('Anita Verma', 'anita.verma@example.com', '9123456780', 'Chandigarh');

INSERT INTO accounts (customer_id, account_type, balance, status) VALUES
(1, 'SAVINGS', 25000.00, 'ACTIVE'),
(2, 'CURRENT', 10000.00, 'ACTIVE'),
(3, 'SAVINGS', 5000.00, 'ACTIVE');

INSERT INTO transactions (account_number, type, amount, remarks) VALUES
(1, 'DEPOSIT', 25000.00, 'Initial deposit on account opening'),
(2, 'DEPOSIT', 10000.00, 'Initial deposit on account opening'),
(3, 'DEPOSIT', 5000.00, 'Initial deposit on account opening');
