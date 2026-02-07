-- V1__init.sql
-- Initial schema and seed data for Supply Deliveries application
-- Creates extensions, tables, constraints, indexes and sample data (3 suppliers, sample prices, admin + supplier accounts)
-- Place in src/main/resources/db/migration/V1__init.sql

-- 1) Extensions (pgcrypto provides gen_random_uuid() and crypt()/gen_salt for bcrypt)
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Start transaction
BEGIN;

-- 2) Suppliers
CREATE TABLE IF NOT EXISTS suppliers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL UNIQUE,
    contact_info TEXT
);

-- 3) Users and roles
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    supplier_id UUID,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

-- User roles: one row per (user, role)
CREATE TABLE IF NOT EXISTS user_roles (
    user_id UUID NOT NULL,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, role),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 4) Supplier prices (each supplier declares prices for product types for a period)
CREATE TABLE IF NOT EXISTS supplier_prices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    supplier_id UUID NOT NULL,
    product_type VARCHAR(100) NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    price_per_kg NUMERIC(14,4) NOT NULL CHECK (price_per_kg >= 0),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT now(),
    CONSTRAINT fk_supplier_prices_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE CASCADE,
    CONSTRAINT chk_period_dates CHECK (period_end >= period_start),
    CONSTRAINT uniq_supplier_product_period UNIQUE (supplier_id, product_type, period_start, period_end)
);

-- 5) Deliveries (one delivery belongs to a supplier and has many items)
CREATE TABLE IF NOT EXISTS deliveries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    supplier_id UUID NOT NULL,
    delivery_date DATE NOT NULL,
    total_weight_kg NUMERIC(18,4),
    total_cost NUMERIC(18,4),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT now(),
    CONSTRAINT fk_deliveries_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE RESTRICT
);

-- 6) Delivery items
CREATE TABLE IF NOT EXISTS delivery_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    delivery_id UUID NOT NULL,
    product_type VARCHAR(100) NOT NULL,
    weight_kg NUMERIC(18,4) NOT NULL CHECK (weight_kg >= 0),
    unit_price NUMERIC(14,4),
    total_cost NUMERIC(18,4),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT now(),
    CONSTRAINT fk_delivery_items_delivery FOREIGN KEY (delivery_id) REFERENCES deliveries(id) ON DELETE CASCADE
);

-- 7) Indexes to speed up common queries
CREATE INDEX IF NOT EXISTS idx_supplier_prices_supplier ON supplier_prices(supplier_id);
CREATE INDEX IF NOT EXISTS idx_supplier_prices_product ON supplier_prices(product_type);
CREATE INDEX IF NOT EXISTS idx_deliveries_date ON deliveries(delivery_date);
CREATE INDEX IF NOT EXISTS idx_delivery_items_product ON delivery_items(product_type);
CREATE INDEX IF NOT EXISTS idx_users_supplier ON users(supplier_id);

-- 8) SAMPLE DATA (3 suppliers, sample prices for 4 product types for 1 year period)
-- NOTE: change sample seed values to suit your needs. Passwords are hashed with pgcrypto's crypt(gen_salt('bf')) (bcrypt).
-- Admin password below is 'admin' (hashed). Change it after deploy or set other password.
-- Supplier sample users created with passwords 'supplier1', 'supplier2', 'supplier3' (hashed). Change in production.

-- Insert suppliers
INSERT INTO suppliers (id, name, contact_info)
VALUES
  (gen_random_uuid(), 'Supplier A', 'contactA@example.com'),
  (gen_random_uuid(), 'Supplier B', 'contactB@example.com'),
  (gen_random_uuid(), 'Supplier C', 'contactC@example.com');

-- Grab supplier ids for later inserts (we'll use simple CTEs to reference them)
-- For seeding prices we use explicit queries that find each supplier by name.

-- Period used for sample prices
-- You may adjust the dates to the real range you need.
DO $$
DECLARE
  s RECORD;
  p_start DATE := '2026-01-01';
  p_end   DATE := '2026-12-31';
BEGIN
  -- Supplier A prices
  INSERT INTO supplier_prices (supplier_id, product_type, period_start, period_end, price_per_kg)
  SELECT id, 'APPLE_GALA', p_start, p_end, 1.20 FROM suppliers WHERE name = 'Supplier A';
  INSERT INTO supplier_prices (supplier_id, product_type, period_start, period_end, price_per_kg)
  SELECT id, 'APPLE_GRANNY', p_start, p_end, 1.10 FROM suppliers WHERE name = 'Supplier A';
  INSERT INTO supplier_prices (supplier_id, product_type, period_start, period_end, price_per_kg)
  SELECT id, 'PEAR_BARTLETT', p_start, p_end, 1.50 FROM suppliers WHERE name = 'Supplier A';
  INSERT INTO supplier_prices (supplier_id, product_type, period_start, period_end, price_per_kg)
  SELECT id, 'PEAR_ANJOU', p_start, p_end, 1.40 FROM suppliers WHERE name = 'Supplier A';

  -- Supplier B prices
  INSERT INTO supplier_prices (supplier_id, product_type, period_start, period_end, price_per_kg)
  SELECT id, 'APPLE_GALA', p_start, p_end, 1.25 FROM suppliers WHERE name = 'Supplier B';
  INSERT INTO supplier_prices (supplier_id, product_type, period_start, period_end, price_per_kg)
  SELECT id, 'APPLE_GRANNY', p_start, p_end, 1.05 FROM suppliers WHERE name = 'Supplier B';
  INSERT INTO supplier_prices (supplier_id, product_type, period_start, period_end, price_per_kg)
  SELECT id, 'PEAR_BARTLETT', p_start, p_end, 1.45 FROM suppliers WHERE name = 'Supplier B';
  INSERT INTO supplier_prices (supplier_id, product_type, period_start, period_end, price_per_kg)
  SELECT id, 'PEAR_ANJOU', p_start, p_end, 1.35 FROM suppliers WHERE name = 'Supplier B';

  -- Supplier C prices
  INSERT INTO supplier_prices (supplier_id, product_type, period_start, period_end, price_per_kg)
  SELECT id, 'APPLE_GALA', p_start, p_end, 1.30 FROM suppliers WHERE name = 'Supplier C';
  INSERT INTO supplier_prices (supplier_id, product_type, period_start, period_end, price_per_kg)
  SELECT id, 'APPLE_GRANNY', p_start, p_end, 1.15 FROM suppliers WHERE name = 'Supplier C';
  INSERT INTO supplier_prices (supplier_id, product_type, period_start, period_end, price_per_kg)
  SELECT id, 'PEAR_BARTLETT', p_start, p_end, 1.55 FROM suppliers WHERE name = 'Supplier C';
  INSERT INTO supplier_prices (supplier_id, product_type, period_start, period_end, price_per_kg)
  SELECT id, 'PEAR_ANJOU', p_start, p_end, 1.45 FROM suppliers WHERE name = 'Supplier C';
END;
$$ LANGUAGE plpgsql;

-- 9) Seed admin user and sample supplier users
-- WARNING: replace the admin password right after the first login. For production: set secure password or do not include admin in migration.
-- Here we use bcrypt via pgcrypto: crypt('plaintext', gen_salt('bf'))
-- NOTE: Spring Security BCryptPasswordEncoder expects BCrypt strings (format $2a$...), crypt(..., gen_salt('bf')) produces compatible format.

-- Create admin user (username: admin, password: admin) — change as needed
INSERT INTO users (username, password, supplier_id)
VALUES ('admin', crypt('admin', gen_salt('bf')), NULL);

-- Assign role ROLE_ADMIN to admin user
INSERT INTO user_roles (user_id, role)
SELECT id, 'ROLE_ADMIN' FROM users WHERE username = 'admin';

-- Create sample supplier users linked to the 3 suppliers
DO $$
DECLARE
  s RECORD;
  uname TEXT;
BEGIN
  FOR s IN SELECT id, name FROM suppliers LOOP
    -- create user for supplier, username pattern: supplier_<letter>
    uname := lower(replace(split_part(s.name, ' ', 2), ' ', '')) || '_' || md5(s.id::text)::text; -- generate somewhat unique username (optional)
    -- for readability we will create simple usernames: supplier_a, supplier_b, supplier_c
    IF s.name = 'Supplier A' THEN uname := 'supplier_a'; END IF;
    IF s.name = 'Supplier B' THEN uname := 'supplier_b'; END IF;
    IF s.name = 'Supplier C' THEN uname := 'supplier_c'; END IF;

    INSERT INTO users (username, password, supplier_id)
    VALUES (uname, crypt(uname, gen_salt('bf')), s.id);
    INSERT INTO user_roles (user_id, role)
    SELECT id, 'ROLE_SUPPLIER' FROM users WHERE username = uname;
  END LOOP;
END;
$$ LANGUAGE plpgsql;

-- 10) Final checks / commit
COMMIT;
