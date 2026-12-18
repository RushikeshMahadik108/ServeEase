-- ============================================================================
-- ServeEase Database Schema & Sample Seed Data (MySQL 8.0+)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS serveease_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE serveease_db;

-- 1. Users (Customers, Professionals, Admins)
CREATE TABLE IF NOT EXISTS users (
  user_id BIGINT NOT NULL AUTO_INCREMENT,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role ENUM('CUSTOMER','ADMIN','PROFESSIONAL') NOT NULL DEFAULT 'CUSTOMER',
  account_status ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id),
  UNIQUE KEY email (email),
  UNIQUE KEY phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 2. Service Categories
CREATE TABLE IF NOT EXISTS service_categories (
  category_id INT NOT NULL AUTO_INCREMENT,
  category_name VARCHAR(100) NOT NULL,
  description TEXT,
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (category_id),
  UNIQUE KEY category_name (category_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 3. Services
CREATE TABLE IF NOT EXISTS services (
  service_id INT NOT NULL AUTO_INCREMENT,
  category_id INT NOT NULL,
  service_name VARCHAR(150) NOT NULL,
  description TEXT,
  base_price DECIMAL(10,2) NOT NULL,
  duration_minutes INT NOT NULL,
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (service_id),
  UNIQUE KEY uq_category_service (category_id, service_name),
  CONSTRAINT fk_service_category FOREIGN KEY (category_id) REFERENCES service_categories (category_id),
  CONSTRAINT services_chk_1 CHECK (base_price >= 0),
  CONSTRAINT services_chk_2 CHECK (duration_minutes > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 4. Customer Saved Addresses
CREATE TABLE IF NOT EXISTS customer_addresses (
  address_id BIGINT NOT NULL AUTO_INCREMENT,
  customer_id BIGINT NOT NULL,
  address_label VARCHAR(50) NOT NULL,
  address_line VARCHAR(255) NOT NULL,
  landmark VARCHAR(150) DEFAULT NULL,
  city VARCHAR(100) NOT NULL,
  state VARCHAR(100) NOT NULL,
  postal_code VARCHAR(10) NOT NULL,
  is_default TINYINT(1) NOT NULL DEFAULT 0,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (address_id),
  UNIQUE KEY uq_address_owner (address_id, customer_id),
  KEY idx_address_customer (customer_id),
  CONSTRAINT fk_address_customer FOREIGN KEY (customer_id) REFERENCES users (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 5. Professional Profiles
CREATE TABLE IF NOT EXISTS professional_profiles (
  user_id BIGINT NOT NULL,
  experience_years INT NOT NULL DEFAULT 0,
  bio TEXT,
  verification_status ENUM('PENDING','VERIFIED','REJECTED') NOT NULL DEFAULT 'PENDING',
  service_city VARCHAR(100) NOT NULL,
  service_state VARCHAR(100) NOT NULL,
  is_available TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id),
  CONSTRAINT fk_professional_user FOREIGN KEY (user_id) REFERENCES users (user_id),
  CONSTRAINT professional_profiles_chk_1 CHECK (experience_years >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 6. Mapping of Services Offered by Each Professional
CREATE TABLE IF NOT EXISTS professional_services (
  professional_id BIGINT NOT NULL,
  service_id INT NOT NULL,
  PRIMARY KEY (professional_id, service_id),
  KEY idx_ps_service (service_id),
  CONSTRAINT fk_ps_professional FOREIGN KEY (professional_id) REFERENCES professional_profiles (user_id),
  CONSTRAINT fk_ps_service FOREIGN KEY (service_id) REFERENCES services (service_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 7. Bookings
CREATE TABLE IF NOT EXISTS bookings (
  booking_id BIGINT NOT NULL AUTO_INCREMENT,
  customer_id BIGINT NOT NULL,
  service_id INT NOT NULL,
  professional_id BIGINT DEFAULT NULL,
  address_id BIGINT NOT NULL,
  service_address_snapshot TEXT NOT NULL,
  scheduled_at DATETIME NOT NULL,
  customer_notes TEXT,
  price_at_booking DECIMAL(10,2) NOT NULL,
  status ENUM('PENDING','ACCEPTED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (booking_id),
  KEY fk_booking_service (service_id),
  KEY fk_booking_address_owner (address_id, customer_id),
  KEY fk_booking_professional_service (professional_id, service_id),
  KEY idx_booking_customer (customer_id),
  KEY idx_booking_professional (professional_id),
  KEY idx_booking_status (status),
  KEY idx_booking_schedule (scheduled_at),
  CONSTRAINT fk_booking_address_owner FOREIGN KEY (address_id, customer_id) REFERENCES customer_addresses (address_id, customer_id),
  CONSTRAINT fk_booking_customer FOREIGN KEY (customer_id) REFERENCES users (user_id),
  CONSTRAINT fk_booking_professional_service FOREIGN KEY (professional_id, service_id) REFERENCES professional_services (professional_id, service_id),
  CONSTRAINT fk_booking_service FOREIGN KEY (service_id) REFERENCES services (service_id),
  CONSTRAINT bookings_chk_1 CHECK (price_at_booking >= 0),
  CONSTRAINT bookings_chk_2 CHECK ((status NOT IN ('ACCEPTED','COMPLETED')) OR (professional_id IS NOT NULL))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 8. Payments (Cash on Completion)
CREATE TABLE IF NOT EXISTS payments (
  payment_id BIGINT NOT NULL AUTO_INCREMENT,
  booking_id BIGINT NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  payment_method ENUM('CASH') NOT NULL DEFAULT 'CASH',
  payment_status ENUM('PENDING','PAID','CANCELLED') NOT NULL DEFAULT 'PENDING',
  paid_at DATETIME DEFAULT NULL,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (payment_id),
  UNIQUE KEY booking_id (booking_id),
  CONSTRAINT fk_payment_booking FOREIGN KEY (booking_id) REFERENCES bookings (booking_id),
  CONSTRAINT payments_chk_1 CHECK (amount >= 0),
  CONSTRAINT payments_chk_2 CHECK ((payment_status <> 'PAID') OR (paid_at IS NOT NULL))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 9. Customer Reviews & Ratings
CREATE TABLE IF NOT EXISTS reviews (
  review_id BIGINT NOT NULL AUTO_INCREMENT,
  booking_id BIGINT NOT NULL,
  customer_id BIGINT NOT NULL,
  professional_id BIGINT NOT NULL,
  service_id INT NOT NULL,
  rating TINYINT NOT NULL,
  comment TEXT,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (review_id),
  UNIQUE KEY uq_review_booking (booking_id),
  KEY idx_review_service (service_id),
  KEY idx_review_professional (professional_id),
  CONSTRAINT fk_review_booking FOREIGN KEY (booking_id) REFERENCES bookings (booking_id),
  CONSTRAINT fk_review_customer FOREIGN KEY (customer_id) REFERENCES users (user_id),
  CONSTRAINT fk_review_professional FOREIGN KEY (professional_id) REFERENCES professional_profiles (user_id),
  CONSTRAINT fk_review_service FOREIGN KEY (service_id) REFERENCES services (service_id),
  CONSTRAINT reviews_chk_rating CHECK (rating BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 10. Partner Enquiries
CREATE TABLE IF NOT EXISTS professional_enquiries (
  enquiry_id BIGINT NOT NULL AUTO_INCREMENT,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  city VARCHAR(100) NOT NULL,
  status ENUM('NEW','CONTACTED','ONBOARDED','CLOSED') NOT NULL DEFAULT 'NEW',
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (enquiry_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ============================================================================
-- Sample Seed Data (Demo password for all seeded accounts: Test@12345)
-- ============================================================================

INSERT IGNORE INTO users (full_name, email, phone, password_hash, role, account_status) VALUES
('ServeEase Admin', 'admin@serveease.com', '9000000001', '$2a$12$DjKTYcH1u6iNeV0qrZCiO.Gd7dUW9UES0ZBfwNPjy/1C99.Fh1q4e', 'ADMIN', 'ACTIVE'),
('Rahul Sharma', 'rahul@gmail.com', '9000000002', '$2a$12$DjKTYcH1u6iNeV0qrZCiO.Gd7dUW9UES0ZBfwNPjy/1C99.Fh1q4e', 'CUSTOMER', 'ACTIVE'),
('Priya Patil', 'priya@gmail.com', '9000000003', '$2a$12$DjKTYcH1u6iNeV0qrZCiO.Gd7dUW9UES0ZBfwNPjy/1C99.Fh1q4e', 'CUSTOMER', 'ACTIVE'),
('Amit Kumar', 'amit.pro@serveease.com', '9000000004', '$2a$12$DjKTYcH1u6iNeV0qrZCiO.Gd7dUW9UES0ZBfwNPjy/1C99.Fh1q4e', 'PROFESSIONAL', 'ACTIVE'),
('Suresh More', 'suresh.pro@serveease.com', '9000000005', '$2a$12$DjKTYcH1u6iNeV0qrZCiO.Gd7dUW9UES0ZBfwNPjy/1C99.Fh1q4e', 'PROFESSIONAL', 'ACTIVE');

INSERT IGNORE INTO service_categories (category_name, description, is_active) VALUES
('Home Services', 'Professional cleaning, plumbing and electrical services for homes', 1),
('Home Cleaning', 'Deep cleaning for bathrooms, kitchens, sofas, and full homes', 1),
('Plumbing & Electrical', 'Certified plumbers and electricians for repairs and installations', 1),
('AC & Appliance Repair', 'AC servicing, washing machine, refrigerator, and RO maintenance', 1),
('Salon & Grooming', 'At-home haircuts, facials, and grooming by trained stylists', 1),
('Painting & Carpentry', 'Furniture assembly, door lock fixes, and wall touch-up painting', 1);

INSERT IGNORE INTO services (category_id, service_name, description, base_price, duration_minutes, is_active)
SELECT category_id, 'Bathroom Cleaning', 'Thorough tile scrubbing, basin & WC sanitization, mirror polishing, and hard-water stain removal.', 499.00, 60, 1
FROM service_categories WHERE category_name = 'Home Services';

INSERT IGNORE INTO services (category_id, service_name, description, base_price, duration_minutes, is_active)
SELECT category_id, 'Kitchen Cleaning', 'Degreasing of chimney, stove, tiles, sink, and exterior cabinets for a spotless kitchen.', 699.00, 90, 1
FROM service_categories WHERE category_name = 'Home Services';

INSERT IGNORE INTO services (category_id, service_name, description, base_price, duration_minutes, is_active)
SELECT category_id, 'Tap Repair', 'Fix dripping taps, replace washers/cartridges, or install standard wall/sink faucets.', 199.00, 45, 1
FROM service_categories WHERE category_name = 'Home Services';

INSERT IGNORE INTO services (category_id, service_name, description, base_price, duration_minutes, is_active)
SELECT category_id, 'Fan Installation', 'Safe installation or replacement of ceiling, exhaust, or wall-mounted fans.', 299.00, 45, 1
FROM service_categories WHERE category_name = 'Home Services';

INSERT IGNORE INTO services (category_id, service_name, description, base_price, duration_minutes, is_active)
SELECT category_id, 'Full Home Deep Cleaning', 'Complete floor scrubbing, window cleaning, dusting, and bathroom/kitchen sanitization for 1-3 BHK homes.', 2499.00, 180, 1
FROM service_categories WHERE category_name = 'Home Cleaning';

INSERT IGNORE INTO services (category_id, service_name, description, base_price, duration_minutes, is_active)
SELECT category_id, 'Sofa & Carpet Shampooing', 'Deep vacuuming and foam shampoo extraction to remove tough stains, dust mites, and odors.', 799.00, 75, 1
FROM service_categories WHERE category_name = 'Home Cleaning';

INSERT IGNORE INTO services (category_id, service_name, description, base_price, duration_minutes, is_active)
SELECT category_id, 'Switchboard & Socket Repair', 'Safe replacement or repair of faulty switches, sockets, MCBs, and wiring faults.', 249.00, 45, 1
FROM service_categories WHERE category_name = 'Plumbing & Electrical';

INSERT IGNORE INTO services (category_id, service_name, description, base_price, duration_minutes, is_active)
SELECT category_id, 'Drain & Sink Unclogging', 'High-pressure manual and mechanical clearing of blocked kitchen sinks and bathroom drains.', 349.00, 45, 1
FROM service_categories WHERE category_name = 'Plumbing & Electrical';

INSERT IGNORE INTO services (category_id, service_name, description, base_price, duration_minutes, is_active)
SELECT category_id, 'AC Foam-Jet Servicing', 'Deep indoor & outdoor unit cleaning with foam jet, filter wash, and cooling pressure check.', 599.00, 60, 1
FROM service_categories WHERE category_name = 'AC & Appliance Repair';

INSERT IGNORE INTO services (category_id, service_name, description, base_price, duration_minutes, is_active)
SELECT category_id, 'Washing Machine Checkup', 'Diagnosis and repair for drum noise, drainage issues, spin failure, and water leakage.', 399.00, 60, 1
FROM service_categories WHERE category_name = 'AC & Appliance Repair';

INSERT IGNORE INTO services (category_id, service_name, description, base_price, duration_minutes, is_active)
SELECT category_id, 'Men''s Haircut & Beard Styling', 'Hygienic doorstep haircut, beard trim, and relaxing head massage with sanitized tools.', 349.00, 45, 1
FROM service_categories WHERE category_name = 'Salon & Grooming';

INSERT IGNORE INTO services (category_id, service_name, description, base_price, duration_minutes, is_active)
SELECT category_id, 'Women''s Classic Facial & Cleanup', 'Relaxing facial ritual using salon-grade botanical kits tailored to your skin type.', 899.00, 60, 1
FROM service_categories WHERE category_name = 'Salon & Grooming';

INSERT IGNORE INTO services (category_id, service_name, description, base_price, duration_minutes, is_active)
SELECT category_id, 'Door Lock & Hinge Repair', 'Repair or replacement of main door locks, cupboard hinges, latches, and handles.', 299.00, 45, 1
FROM service_categories WHERE category_name = 'Painting & Carpentry';

INSERT IGNORE INTO professional_profiles (user_id, experience_years, bio, verification_status, service_city, service_state, is_available)
SELECT user_id, 3, 'Experienced home cleaning professional.', 'VERIFIED', 'Pune', 'Maharashtra', 1
FROM users WHERE email = 'amit.pro@serveease.com';

INSERT IGNORE INTO professional_profiles (user_id, experience_years, bio, verification_status, service_city, service_state, is_available)
SELECT user_id, 5, 'Experienced plumbing and electrical service professional.', 'VERIFIED', 'Pune', 'Maharashtra', 1
FROM users WHERE email = 'suresh.pro@serveease.com';

INSERT IGNORE INTO professional_services (professional_id, service_id)
SELECT u.user_id, s.service_id
FROM users u, services s
WHERE u.email = 'amit.pro@serveease.com'
  AND s.service_name IN ('Bathroom Cleaning', 'Kitchen Cleaning', 'Full Home Deep Cleaning', 'Sofa & Carpet Shampooing');

INSERT IGNORE INTO professional_services (professional_id, service_id)
SELECT u.user_id, s.service_id
FROM users u, services s
WHERE u.email = 'suresh.pro@serveease.com'
  AND s.service_name IN ('Tap Repair', 'Fan Installation', 'Switchboard & Socket Repair', 'Drain & Sink Unclogging', 'AC Foam-Jet Servicing', 'Washing Machine Checkup', 'Door Lock & Hinge Repair');

INSERT IGNORE INTO customer_addresses (customer_id, address_label, address_line, landmark, city, state, postal_code, is_default)
SELECT user_id, 'Home', 'Flat 302, Demo Residency', 'Near Main Road', 'Pune', 'Maharashtra', '411001', 1
FROM users WHERE email = 'rahul@gmail.com'
  AND NOT EXISTS (SELECT 1 FROM customer_addresses ca WHERE ca.customer_id = users.user_id);

INSERT IGNORE INTO customer_addresses (customer_id, address_label, address_line, landmark, city, state, postal_code, is_default)
SELECT user_id, 'Home', 'House 15, Demo Park', 'Near City Garden', 'Pune', 'Maharashtra', '411004', 1
FROM users WHERE email = 'priya@gmail.com'
  AND NOT EXISTS (SELECT 1 FROM customer_addresses ca WHERE ca.customer_id = users.user_id);
