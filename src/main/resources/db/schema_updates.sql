-- ServeEase Schema & Seed Additions (non-destructive / idempotent)
-- Compatible with MySQL 8.0+

USE serveease_db;

-- 1. Customer Reviews & Ratings for Completed Bookings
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

-- 2. Additional Urban Company-style Service Categories
INSERT IGNORE INTO service_categories (category_name, description, is_active) VALUES
('Home Cleaning', 'Deep cleaning for bathrooms, kitchens, sofas, and full homes', 1),
('Plumbing & Electrical', 'Certified plumbers and electricians for repairs and installations', 1),
('AC & Appliance Repair', 'AC servicing, washing machine, refrigerator, and RO maintenance', 1),
('Salon & Grooming', 'At-home haircuts, facials, and grooming by trained stylists', 1),
('Painting & Carpentry', 'Furniture assembly, door lock fixes, and wall touch-up painting', 1);

-- 3. Additional Services across Categories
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

-- 4. Map existing verified demo professionals (4 and 5) to relevant new services so booking works out of the box
INSERT IGNORE INTO professional_services (professional_id, service_id)
SELECT 4, service_id FROM services WHERE service_name IN ('Full Home Deep Cleaning', 'Sofa & Carpet Shampooing');

INSERT IGNORE INTO professional_services (professional_id, service_id)
SELECT 5, service_id FROM services WHERE service_name IN ('Switchboard & Socket Repair', 'Drain & Sink Unclogging', 'AC Foam-Jet Servicing', 'Washing Machine Checkup', 'Door Lock & Hinge Repair');

-- 5. Seed initial reviews for already completed demo bookings (2 and 4) if not already reviewed
INSERT IGNORE INTO reviews (booking_id, customer_id, professional_id, service_id, rating, comment)
SELECT b.booking_id, b.customer_id, b.professional_id, b.service_id, 5, 'Spotless work and very punctual! Left the kitchen sparkling clean.'
FROM bookings b
WHERE b.booking_id = 2 AND b.status = 'COMPLETED' AND b.professional_id IS NOT NULL;

INSERT IGNORE INTO reviews (booking_id, customer_id, professional_id, service_id, rating, comment)
SELECT b.booking_id, b.customer_id, b.professional_id, b.service_id, 5, 'Quick installation, neat wiring, and polite behavior.'
FROM bookings b
WHERE b.booking_id = 4 AND b.status = 'COMPLETED' AND b.professional_id IS NOT NULL;
