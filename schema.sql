-- POS System Database Schema
-- Production MySQL Schema
-- Run this BEFORE deploying to production
-- Database: nehapos_shops

CREATE DATABASE IF NOT EXISTS nehapos_shops;
USE nehapos_shops;

-- Table: store
CREATE TABLE IF NOT EXISTS store (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  store_name VARCHAR(255) NOT NULL,
  email VARCHAR(255),
  phone VARCHAR(20),
  address VARCHAR(500),
  city VARCHAR(100),
  state VARCHAR(100),
  country VARCHAR(100),
  postal_code VARCHAR(20),
  store_admin_id BIGINT,
  logo_url VARCHAR(500),
  created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  UNIQUE KEY uk_store_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: branch
CREATE TABLE IF NOT EXISTS branch (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  branch_name VARCHAR(255) NOT NULL,
  email VARCHAR(255),
  phone VARCHAR(20),
  address VARCHAR(500),
  city VARCHAR(100),
  state VARCHAR(100),
  country VARCHAR(100),
  postal_code VARCHAR(20),
  store_id BIGINT,
  created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  UNIQUE KEY uk_branch_email (email),
  FOREIGN KEY (store_id) REFERENCES store(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: user
CREATE TABLE IF NOT EXISTS user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  password VARCHAR(255),
  phone VARCHAR(20),
  role ENUM('ROLE_SUPER_ADMIN','ROLE_STORE_ADMIN','ROLE_STORE_MANAGER','ROLE_BRANCH_ADMIN','ROLE_BRANCH_MANAGER','ROLE_BRANCH_CASHIER','ROLE_CUSTOMER') NOT NULL DEFAULT 'ROLE_CUSTOMER',
  branch_id BIGINT,
  store_id BIGINT,
  is_active BOOLEAN DEFAULT true,
  two_factor_enabled BOOLEAN DEFAULT false,
  created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  UNIQUE KEY uk_user_email (email),
  FOREIGN KEY (branch_id) REFERENCES branch(id) ON DELETE SET NULL,
  FOREIGN KEY (store_id) REFERENCES store(id) ON DELETE CASCADE,
  INDEX idx_user_role (role),
  INDEX idx_user_store (store_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: category
CREATE TABLE IF NOT EXISTS category (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  category_name VARCHAR(255) NOT NULL,
  description TEXT,
  store_id BIGINT NOT NULL,
  created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  FOREIGN KEY (store_id) REFERENCES store(id) ON DELETE CASCADE,
  INDEX idx_category_store (store_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: product
CREATE TABLE IF NOT EXISTS product (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  product_name VARCHAR(255) NOT NULL,
  description TEXT,
  price DOUBLE,
  selling_price DOUBLE,
  quantity INT,
  category_id BIGINT,
  store_id BIGINT NOT NULL,
  sku VARCHAR(100),
  barcode VARCHAR(100),
  brand VARCHAR(100),
  discount_percent DOUBLE,
  created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE SET NULL,
  FOREIGN KEY (store_id) REFERENCES store(id) ON DELETE CASCADE,
  UNIQUE KEY uk_product_sku (sku, store_id),
  INDEX idx_product_store (store_id),
  INDEX idx_product_category (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: customer
CREATE TABLE IF NOT EXISTS customer (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(255) NOT NULL,
  email VARCHAR(255),
  phone VARCHAR(20),
  loyalty_points DOUBLE NOT NULL DEFAULT 0,
  store_id BIGINT,
  created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  FOREIGN KEY (store_id) REFERENCES store(id) ON DELETE CASCADE,
  INDEX idx_customer_store (store_id),
  INDEX idx_customer_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: order_table
CREATE TABLE IF NOT EXISTS order_table (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  total_amount DOUBLE,
  status ENUM('PENDING','CONFIRMED','SHIPPED','DELIVERED','CANCELLED') DEFAULT 'PENDING',
  payment_type ENUM('CASH','CREDIT_CARD','DEBIT_CARD','UPI','NET_BANKING','RAZORPAY','STRIPE') DEFAULT 'CASH',
  branch_id BIGINT,
  cashier_id BIGINT,
  customer_id BIGINT,
  created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  FOREIGN KEY (branch_id) REFERENCES branch(id) ON DELETE SET NULL,
  FOREIGN KEY (cashier_id) REFERENCES user(id) ON DELETE SET NULL,
  FOREIGN KEY (customer_id) REFERENCES customer(id) ON DELETE SET NULL,
  INDEX idx_order_branch (branch_id),
  INDEX idx_order_cashier (cashier_id),
  INDEX idx_order_customer (customer_id),
  INDEX idx_order_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: order_item
CREATE TABLE IF NOT EXISTS order_item (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  quantity INT NOT NULL,
  price DOUBLE NOT NULL,
  product_id BIGINT,
  order_id BIGINT NOT NULL,
  created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  FOREIGN KEY (product_id) REFERENCES product(id) ON DELETE SET NULL,
  FOREIGN KEY (order_id) REFERENCES order_table(id) ON DELETE CASCADE,
  INDEX idx_order_item_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: payment_order
CREATE TABLE IF NOT EXISTS payment_order (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  amount DOUBLE,
  payment_link_id VARCHAR(255),
  payment_link_url VARCHAR(500),
  payment_id VARCHAR(255),
  razorpay_order_id VARCHAR(255),
  status ENUM('PENDING','SUCCESS','FAILED','CANCELLED') DEFAULT 'PENDING',
  user_id BIGINT,
  created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE SET NULL,
  INDEX idx_payment_user (user_id),
  INDEX idx_payment_razorpay_order (razorpay_order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: inventory
CREATE TABLE IF NOT EXISTS inventory (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  product_id BIGINT,
  branch_id BIGINT,
  quantity INT,
  reorder_level INT,
  created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  FOREIGN KEY (product_id) REFERENCES product(id) ON DELETE CASCADE,
  FOREIGN KEY (branch_id) REFERENCES branch(id) ON DELETE CASCADE,
  UNIQUE KEY uk_inventory_product_branch (product_id, branch_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: refund
CREATE TABLE IF NOT EXISTS refund (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  amount DOUBLE,
  reason TEXT,
  status ENUM('PENDING','APPROVED','REJECTED','COMPLETED') DEFAULT 'PENDING',
  order_id BIGINT,
  created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  FOREIGN KEY (order_id) REFERENCES order_table(id) ON DELETE CASCADE,
  INDEX idx_refund_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: subscription_plan
CREATE TABLE IF NOT EXISTS subscription_plan (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  plan_name VARCHAR(255),
  description TEXT,
  price DOUBLE,
  duration_days INT,
  features TEXT,
  is_active BOOLEAN DEFAULT true,
  created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: subscription
CREATE TABLE IF NOT EXISTS subscription (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  plan_id BIGINT,
  user_id BIGINT,
  start_date DATE,
  end_date DATE,
  status ENUM('ACTIVE','EXPIRED','CANCELLED') DEFAULT 'ACTIVE',
  created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  FOREIGN KEY (plan_id) REFERENCES subscription_plan(id) ON DELETE SET NULL,
  FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create indexes for performance
CREATE INDEX idx_order_table_created ON order_table(created_at DESC);
CREATE INDEX idx_order_table_total ON order_table(total_amount);
CREATE INDEX idx_product_price ON product(selling_price);
CREATE INDEX idx_customer_loyalty ON customer(loyalty_points);

-- Verify schema created
SELECT 'Schema created successfully' AS status;
