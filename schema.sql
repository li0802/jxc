
-- MySQL 8.0 schema for Bookshop ERP

CREATE DATABASE IF NOT EXISTS bookshop DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE bookshop;


SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ===== Core & Security =====
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  full_name VARCHAR(128),
  email VARCHAR(128),
  phone VARCHAR(32),
  is_active TINYINT(1) DEFAULT 1,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE roles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(64) UNIQUE NOT NULL, -- ADMIN / MANAGER / PURCHASER / WAREHOUSE / CASHIER / FINANCE
  name_zh VARCHAR(64) NOT NULL
);

CREATE TABLE permissions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(128) UNIQUE NOT NULL,
  description VARCHAR(255)
);

CREATE TABLE user_roles (
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, role_id),
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE role_permissions (
  role_id BIGINT NOT NULL,
  permission_id BIGINT NOT NULL,
  PRIMARY KEY (role_id, permission_id),
  FOREIGN KEY (role_id) REFERENCES roles(id),
  FOREIGN KEY (permission_id) REFERENCES permissions(id)
);

CREATE TABLE audit_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  action VARCHAR(64) NOT NULL,
  entity VARCHAR(64) NOT NULL,
  entity_id BIGINT,
  details JSON,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ===== Master Data =====
CREATE TABLE categories(
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(128) NOT NULL,
  parent_id BIGINT NULL,
  FOREIGN KEY (parent_id) REFERENCES categories(id)
);

CREATE TABLE books (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  isbn13 VARCHAR(13) UNIQUE,
  internal_sku VARCHAR(32) UNIQUE,
  title VARCHAR(256) NOT NULL,
  author VARCHAR(128),
  publisher VARCHAR(128),
  list_price DECIMAL(10,2),
  tax_rate DECIMAL(5,2) DEFAULT 0.00,
  enabled TINYINT(1) DEFAULT 1,
  category_id BIGINT,
  tags JSON,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE suppliers(
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(128) NOT NULL,
  contact VARCHAR(128),
  phone VARCHAR(32),
  email VARCHAR(128),
  tax_no VARCHAR(64),
  address VARCHAR(255),
  payment_terms VARCHAR(64),
  is_active TINYINT(1) DEFAULT 1
);

CREATE TABLE customers(
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(128) NOT NULL,
  phone VARCHAR(32),
  email VARCHAR(128),
  level VARCHAR(32), -- member tier
  points INT DEFAULT 0,
  is_active TINYINT(1) DEFAULT 1,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE locations(
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(32) UNIQUE NOT NULL,
  name VARCHAR(128) NOT NULL,
  type VARCHAR(16) NOT NULL -- STORE / WAREHOUSE
);

-- ===== Inventory =====
CREATE TABLE stock_balance (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  book_id BIGINT NOT NULL,
  location_id BIGINT NOT NULL,
  qty DECIMAL(12,2) DEFAULT 0,
  avg_cost DECIMAL(12,4) DEFAULT 0,
  UNIQUE KEY uk_bal (book_id, location_id),
  FOREIGN KEY (book_id) REFERENCES books(id),
  FOREIGN KEY (location_id) REFERENCES locations(id)
);

CREATE TABLE stock_ledger (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  book_id BIGINT NOT NULL,
  location_id BIGINT NOT NULL,
  qty_change DECIMAL(12,2) NOT NULL,
  cost DECIMAL(12,4) NULL,
  reason VARCHAR(32) NOT NULL, -- GRN / SO / ADJ / RTN_SALES / RTN_PURCHASE / TRANSFER / COUNT
  ref_type VARCHAR(32),
  ref_id BIGINT,
  FOREIGN KEY (book_id) REFERENCES books(id),
  FOREIGN KEY (location_id) REFERENCES locations(id),
  INDEX idx_book_loc_time (book_id, location_id, event_time)
);

CREATE TABLE stock_batches (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  book_id BIGINT NOT NULL,
  location_id BIGINT NOT NULL,
  batch_no VARCHAR(64),
  qty DECIMAL(12,2) NOT NULL,
  unit_cost DECIMAL(12,4) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (book_id) REFERENCES books(id),
  FOREIGN KEY (location_id) REFERENCES locations(id)
);

CREATE TABLE inventory_adjustments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  location_id BIGINT NOT NULL,
  reason VARCHAR(32) NOT NULL, -- LOSS / GAIN / CORRECTION / COUNT_DIFF
  note VARCHAR(255),
  created_by BIGINT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (location_id) REFERENCES locations(id),
  FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE inventory_adjustment_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  adjustment_id BIGINT NOT NULL,
  book_id BIGINT NOT NULL,
  qty_change DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (adjustment_id) REFERENCES inventory_adjustments(id),
  FOREIGN KEY (book_id) REFERENCES books(id)
);

CREATE TABLE transfer_orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  from_location_id BIGINT NOT NULL,
  to_location_id BIGINT NOT NULL,
  status VARCHAR(16) DEFAULT 'DRAFT', -- DRAFT / SHIPPED / RECEIVED / VOID
  created_by BIGINT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (from_location_id) REFERENCES locations(id),
  FOREIGN KEY (to_location_id) REFERENCES locations(id),
  FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE transfer_order_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  transfer_id BIGINT NOT NULL,
  book_id BIGINT NOT NULL,
  qty DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (transfer_id) REFERENCES transfer_orders(id),
  FOREIGN KEY (book_id) REFERENCES books(id)
);

-- ===== Purchasing =====
CREATE TABLE purchase_orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  po_no VARCHAR(32) UNIQUE,
  supplier_id BIGINT NOT NULL,
  status VARCHAR(16) DEFAULT 'DRAFT', -- DRAFT / APPROVED / VOID
  currency VARCHAR(8) DEFAULT 'CNY',
  tax_rate DECIMAL(5,2) DEFAULT 0.00,
  created_by BIGINT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  approved_by BIGINT NULL,
  approved_at TIMESTAMP NULL,
  FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
  FOREIGN KEY (created_by) REFERENCES users(id),
  FOREIGN KEY (approved_by) REFERENCES users(id)
);

CREATE TABLE purchase_order_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  po_id BIGINT NOT NULL,
  book_id BIGINT NOT NULL,
  qty DECIMAL(12,2) NOT NULL,
  unit_cost DECIMAL(12,4) NOT NULL,
  discount DECIMAL(6,2) DEFAULT 0.00,
  tax_rate DECIMAL(5,2) DEFAULT 0.00,
  FOREIGN KEY (po_id) REFERENCES purchase_orders(id),
  FOREIGN KEY (book_id) REFERENCES books(id)
);

CREATE TABLE grn (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  grn_no VARCHAR(32) UNIQUE,
  po_id BIGINT,
  location_id BIGINT NOT NULL,
  received_by BIGINT,
  received_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (po_id) REFERENCES purchase_orders(id),
  FOREIGN KEY (location_id) REFERENCES locations(id),
  FOREIGN KEY (received_by) REFERENCES users(id)
);

CREATE TABLE grn_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  grn_id BIGINT NOT NULL,
  book_id BIGINT NOT NULL,
  qty DECIMAL(12,2) NOT NULL,
  unit_cost DECIMAL(12,4) NOT NULL,
  FOREIGN KEY (grn_id) REFERENCES grn(id),
  FOREIGN KEY (book_id) REFERENCES books(id)
);

CREATE TABLE ap_bills (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  supplier_id BIGINT NOT NULL,
  grn_id BIGINT,
  amount DECIMAL(14,2) NOT NULL,
  balance DECIMAL(14,2) NOT NULL,
  due_date DATE,
  status VARCHAR(16) DEFAULT 'OPEN', -- OPEN / PARTIAL / PAID / VOID
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
  FOREIGN KEY (grn_id) REFERENCES grn(id)
);

CREATE TABLE payments_out (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  bill_id BIGINT NOT NULL,
  amount DECIMAL(14,2) NOT NULL,
  method VARCHAR(16), -- CASH / BANK / THIRD
  paid_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (bill_id) REFERENCES ap_bills(id)
);

CREATE TABLE purchase_returns (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  supplier_id BIGINT NOT NULL,
  location_id BIGINT NOT NULL,
  created_by BIGINT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
  FOREIGN KEY (location_id) REFERENCES locations(id),
  FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE purchase_return_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  rtv_id BIGINT NOT NULL,
  book_id BIGINT NOT NULL,
  qty DECIMAL(12,2) NOT NULL,
  unit_cost DECIMAL(12,4) NOT NULL,
  FOREIGN KEY (rtv_id) REFERENCES purchase_returns(id),
  FOREIGN KEY (book_id) REFERENCES books(id)
);

-- ===== Sales =====
CREATE TABLE sales_orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  so_no VARCHAR(32) UNIQUE,
  customer_id BIGINT,
  location_id BIGINT NOT NULL,
  status VARCHAR(16) DEFAULT 'DRAFT', -- DRAFT / CONFIRMED / VOID
  created_by BIGINT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (customer_id) REFERENCES customers(id),
  FOREIGN KEY (location_id) REFERENCES locations(id),
  FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE sales_order_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  so_id BIGINT NOT NULL,
  book_id BIGINT NOT NULL,
  qty DECIMAL(12,2) NOT NULL,
  unit_price DECIMAL(12,4) NOT NULL,
  discount DECIMAL(6,2) DEFAULT 0.00,
  tax_rate DECIMAL(5,2) DEFAULT 0.00,
  FOREIGN KEY (so_id) REFERENCES sales_orders(id),
  FOREIGN KEY (book_id) REFERENCES books(id)
);

CREATE TABLE invoices (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  so_id BIGINT NOT NULL,
  invoice_no VARCHAR(32) UNIQUE,
  total_amount DECIMAL(14,2) NOT NULL,
  issued_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (so_id) REFERENCES sales_orders(id)
);

CREATE TABLE ar_bills (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  customer_id BIGINT NOT NULL,
  so_id BIGINT,
  amount DECIMAL(14,2) NOT NULL,
  balance DECIMAL(14,2) NOT NULL,
  due_date DATE,
  status VARCHAR(16) DEFAULT 'OPEN',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (customer_id) REFERENCES customers(id),
  FOREIGN KEY (so_id) REFERENCES sales_orders(id)
);

CREATE TABLE payments_in (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  bill_id BIGINT NOT NULL,
  amount DECIMAL(14,2) NOT NULL,
  method VARCHAR(16), -- CASH / CARD / THIRD
  received_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (bill_id) REFERENCES ar_bills(id)
);

CREATE TABLE sales_returns (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  so_id BIGINT,
  location_id BIGINT NOT NULL,
  created_by BIGINT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (so_id) REFERENCES sales_orders(id),
  FOREIGN KEY (location_id) REFERENCES locations(id),
  FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE sales_return_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  sr_id BIGINT NOT NULL,
  book_id BIGINT NOT NULL,
  qty DECIMAL(12,2) NOT NULL,
  unit_price DECIMAL(12,4) NOT NULL,
  FOREIGN KEY (sr_id) REFERENCES sales_returns(id),
  FOREIGN KEY (book_id) REFERENCES books(id)
);

SET FOREIGN_KEY_CHECKS = 1;

-- Seed minimal data
INSERT INTO roles(code, name_zh) VALUES
 ('ADMIN','管理员'),('MANAGER','店长'),('PURCHASER','采购员'),('WAREHOUSE','库管'),
 ('CASHIER','收银员'),('FINANCE','财务');

INSERT INTO users(username, password_hash, full_name, email) VALUES
 ('admin', '$2a$10$XvYp6bW2XvYp6bW2XvYp6Oq5d8xw5u8zQJcgrZQ3B6sG6m7W5i4Du', '系统管理员', 'admin@example.com'); -- bcrypt placeholder

INSERT INTO user_roles(user_id, role_id)
 SELECT u.id, r.id FROM users u, roles r WHERE u.username='admin' AND r.code='ADMIN';

INSERT INTO locations(code,name,type) VALUES ('MAIN','主店','STORE');
