-- ============================================================================
-- Online Real Estate Management System (EstateHub) - Relational Database Schema
-- Compatible with MySQL 8+ and H2 Database (ANSI SQL)
-- ============================================================================

-- Drop child tables first if re-initializing cleanly
DROP TABLE IF EXISTS activity_logs;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS messages;
DROP TABLE IF EXISTS rental_agreements;
DROP TABLE IF EXISTS rental_applications;
DROP TABLE IF EXISTS appointments;
DROP TABLE IF EXISTS property_inquiries;
DROP TABLE IF EXISTS property_images;
DROP TABLE IF EXISTS properties;
DROP TABLE IF EXISTS property_categories;
DROP TABLE IF EXISTS system_settings;
DROP TABLE IF EXISTS users;

-- 1. Users (Admins, Property Managers / Agents, Tenants)
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(40) NOT NULL,
    phone_number VARCHAR(30),
    bio TEXT,
    rental_history_notes TEXT,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Property Categories
CREATE TABLE property_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(60) NOT NULL UNIQUE,
    slug VARCHAR(60) NOT NULL UNIQUE,
    description VARCHAR(255),
    icon_class VARCHAR(60) DEFAULT 'bi-building',
    image_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Properties
CREATE TABLE properties (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    address VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(60),
    zip_code VARCHAR(20),
    price DOUBLE NOT NULL,
    security_deposit DOUBLE,
    bedrooms INT DEFAULT 1,
    bathrooms INT DEFAULT 1,
    area_sq_ft DOUBLE,
    property_type VARCHAR(60) DEFAULT 'Apartment',
    category_id BIGINT,
    image_url VARCHAR(500),
    status VARCHAR(40) NOT NULL DEFAULT 'PENDING_APPROVAL',
    rejection_reason VARCHAR(500),
    manager_id BIGINT NOT NULL,
    views_count INT NOT NULL DEFAULT 0,
    is_featured BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_property_category FOREIGN KEY (category_id) REFERENCES property_categories(id) ON DELETE SET NULL,
    CONSTRAINT fk_property_manager FOREIGN KEY (manager_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_property_price CHECK (price > 0)
);

-- 4. Property Images (Multi-Photo Gallery)
CREATE TABLE property_images (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    property_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    caption VARCHAR(150),
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    display_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_image_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE
);

-- 5. Property & General Inquiries
CREATE TABLE property_inquiries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    property_id BIGINT,
    user_id BIGINT,
    sender_name VARCHAR(100) NOT NULL,
    sender_email VARCHAR(120) NOT NULL,
    sender_phone VARCHAR(30),
    subject VARCHAR(150),
    message TEXT NOT NULL,
    inquiry_type VARCHAR(20) NOT NULL DEFAULT 'GENERAL',
    status VARCHAR(20) NOT NULL DEFAULT 'NEW',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_inquiry_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE SET NULL,
    CONSTRAINT fk_inquiry_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- 6. Property Viewing Appointments
CREATE TABLE appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    property_id BIGINT NOT NULL,
    visitor_id BIGINT,
    agent_id BIGINT NOT NULL,
    visitor_name VARCHAR(100) NOT NULL,
    visitor_email VARCHAR(120) NOT NULL,
    visitor_phone VARCHAR(30),
    appointment_date DATE NOT NULL,
    time_slot VARCHAR(40) NOT NULL,
    notes TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_appointment_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_appointment_visitor FOREIGN KEY (visitor_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_appointment_agent FOREIGN KEY (agent_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 7. Rental Applications
CREATE TABLE rental_applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    property_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    move_in_date DATE NOT NULL,
    monthly_income DOUBLE,
    occupation VARCHAR(120),
    notes TEXT,
    rejection_reason VARCHAR(500),
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_app_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_app_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 8. Rental Agreements
CREATE TABLE rental_agreements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    property_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    manager_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    monthly_rent DOUBLE NOT NULL,
    security_deposit DOUBLE,
    terms_and_conditions TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_agree_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_agree_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_agree_manager FOREIGN KEY (manager_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 9. Direct Messages
CREATE TABLE messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sender_id BIGINT NOT NULL,
    recipient_id BIGINT NOT NULL,
    property_id BIGINT,
    subject VARCHAR(200),
    content TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_msg_sender FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_msg_recipient FOREIGN KEY (recipient_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_msg_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE SET NULL
);

-- 10. Notifications
CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recipient_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    link VARCHAR(255),
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_recipient FOREIGN KEY (recipient_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 11. Activity Logs
CREATE TABLE activity_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    action VARCHAR(80) NOT NULL,
    details TEXT,
    ip_address VARCHAR(60),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_log_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- 12. System Settings
CREATE TABLE system_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    setting_key VARCHAR(100) NOT NULL UNIQUE,
    setting_value TEXT,
    description VARCHAR(255),
    category VARCHAR(60)
);

-- Indexes for frequent search & filter queries
CREATE INDEX idx_properties_status_city ON properties(status, city);
CREATE INDEX idx_properties_price ON properties(price);
CREATE INDEX idx_inquiries_status ON property_inquiries(status);
CREATE INDEX idx_appointments_date ON appointments(appointment_date);

-- ============================================================================
-- Sample Seed Records (Matches DataInitializer for standalone SQL execution)
-- Note: Passwords shown below use BCrypt placeholder hashes; when booted via
-- Spring Boot, DataInitializer automatically encodes demo passwords securely.
-- ============================================================================

INSERT INTO property_categories (id, name, slug, description, icon_class, image_url) VALUES
(1, 'Apartment', 'apartment', 'Modern city apartments and high-rise lofts', 'bi-building', 'https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?auto=format&fit=crop&w=600&q=80'),
(2, 'Villa', 'villa', 'Spacious private villas with gardens and pools', 'bi-house-heart', 'https://images.unsplash.com/photo-1580587771525-78b9dba3b914?auto=format&fit=crop&w=600&q=80'),
(3, 'Condo', 'condo', 'Waterfront and amenity-rich condominiums', 'bi-buildings', 'https://images.unsplash.com/photo-1512917774080-9991f1c4c750?auto=format&fit=crop&w=600&q=80'),
(4, 'Studio', 'studio', 'Efficient open-plan studios near urban hubs', 'bi-door-open', 'https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=600&q=80'),
(5, 'Townhouse', 'townhouse', 'Multi-level family townhomes in vibrant neighborhoods', 'bi-houses', 'https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=600&q=80');

INSERT INTO users (id, name, email, password, role, phone_number, bio, enabled) VALUES
(1, 'System Administrator', 'admin@realestate.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOHiH5x8o9p0nH2Z3x4v5u6t7s8r9q0p2', 'ROLE_ADMIN', '+1 (555) 100-2000', 'Platform Administrator', TRUE),
(2, 'Sarah Jenkins', 'manager@realestate.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOHiH5x8o9p0nH2Z3x4v5u6t7s8r9q0p2', 'ROLE_PROPERTY_MANAGER', '+1 (555) 234-5678', 'Licensed Property Manager with 8+ years managing luxury residences.', TRUE),
(3, 'David Miller', 'david@realestate.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOHiH5x8o9p0nH2Z3x4v5u6t7s8r9q0p2', 'ROLE_PROPERTY_MANAGER', '+1 (555) 345-6789', 'Senior Real Estate Advisor specializing in waterfront condos and villas.', TRUE),
(4, 'Alex Johnson', 'tenant@realestate.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOHiH5x8o9p0nH2Z3x4v5u6t7s8r9q0p2', 'ROLE_TENANT', '+1 (555) 987-6543', 'Software Engineer working remotely.', TRUE),
(5, 'Emily Davis', 'emily@realestate.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOHiH5x8o9p0nH2Z3x4v5u6t7s8r9q0p2', 'ROLE_TENANT', '+1 (555) 876-5432', 'Postgraduate medical researcher.', TRUE);

INSERT INTO properties (id, title, description, address, city, state, zip_code, price, security_deposit, bedrooms, bathrooms, area_sq_ft, property_type, category_id, image_url, status, manager_id, views_count, is_featured) VALUES
(1, 'Luxury Downtown Loft with Skyline Views', 'Stunning contemporary loft located in the heart of downtown with panoramic windows.', '450 Market Street, Apt 14B', 'San Francisco', 'CA', '94105', 2800.00, 2800.00, 2, 2, 1150.0, 'Apartment', 1, 'https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?auto=format&fit=crop&w=1000&q=80', 'APPROVED', 2, 142, TRUE),
(2, 'Modern Sunset Villa with Private Garden', 'Spacious suburban villa with fenced backyard, heated pool, and solar panels.', '782 Meadowlark Lane', 'Austin', 'TX', '78704', 3500.00, 3500.00, 4, 3, 2600.0, 'Villa', 2, 'https://images.unsplash.com/photo-1580587771525-78b9dba3b914?auto=format&fit=crop&w=1000&q=80', 'APPROVED', 2, 210, TRUE),
(3, 'Chic Minimalist Studio near Tech Campus', 'Bright open-concept studio with fiber internet and secure keycard entry.', '120 Innovation Way, Unit 302', 'Seattle', 'WA', '98109', 1350.00, 1350.00, 1, 1, 550.0, 'Studio', 4, 'https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=1000&q=80', 'APPROVED', 3, 89, TRUE),
(4, 'Sunlit Waterfront Condo with Balcony', 'Direct oceanfront views, concierge service, and covered parking.', '2200 Ocean Boulevard, Suite 8A', 'Miami', 'FL', '33139', 2950.00, 2950.00, 2, 2, 1280.0, 'Condo', 3, 'https://images.unsplash.com/photo-1512917774080-9991f1c4c750?auto=format&fit=crop&w=1000&q=80', 'APPROVED', 3, 320, TRUE),
(5, 'Newly Renovated Townhouse with Rooftop Deck', '3-story townhouse with marble countertops and rooftop entertaining deck.', '514 Elm Street', 'Chicago', 'IL', '60614', 2400.00, 2400.00, 3, 2, 1800.0, 'Townhouse', 5, 'https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=1000&q=80', 'PENDING_APPROVAL', 2, 15, FALSE),
(6, 'Executive High-Rise Penthouse', 'Exclusive top-floor residence with wrap-around balcony and private elevator.', '100 Central Park West, Penthouse 2', 'New York', 'NY', '10023', 4900.00, 4900.00, 3, 3, 2200.0, 'Apartment', 1, 'https://images.unsplash.com/photo-1600607687939-ce8a6c25118c?auto=format&fit=crop&w=1000&q=80', 'RENTED', 3, 450, TRUE);

INSERT INTO property_images (property_id, image_url, caption, is_primary, display_order) VALUES
(1, 'https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?auto=format&fit=crop&w=1000&q=80', 'Primary Exterior View', TRUE, 1),
(1, 'https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=1000&q=80', 'Living Area', FALSE, 2),
(2, 'https://images.unsplash.com/photo-1580587771525-78b9dba3b914?auto=format&fit=crop&w=1000&q=80', 'Villa Front Elevation', TRUE, 1),
(2, 'https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=1000&q=80', 'Garden & Patio', FALSE, 2),
(3, 'https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=1000&q=80', 'Studio Main Room', TRUE, 1),
(4, 'https://images.unsplash.com/photo-1512917774080-9991f1c4c750?auto=format&fit=crop&w=1000&q=80', 'Waterfront Facade', TRUE, 1);

INSERT INTO property_inquiries (property_id, user_id, sender_name, sender_email, sender_phone, subject, message, inquiry_type, status) VALUES
(2, 4, 'Alex Johnson', 'tenant@realestate.com', '+1 (555) 987-6543', 'Pet policy and solar savings inquiry', 'Hi Sarah, are small dogs permitted at the Modern Sunset Villa?', 'PROPERTY', 'NEW'),
(NULL, NULL, 'Sophia Martinez', 'sophia.martinez@example.com', '+1 (555) 412-8890', 'Corporate relocation housing assistance', 'Do you offer corporate lease packages for relocating engineers?', 'GENERAL', 'CONTACTED');

INSERT INTO appointments (property_id, visitor_id, agent_id, visitor_name, visitor_email, visitor_phone, appointment_date, time_slot, notes, status) VALUES
(1, 4, 2, 'Alex Johnson', 'tenant@realestate.com', '+1 (555) 987-6543', '2026-12-15', '10:30 AM - 11:15 AM', 'Interested in garage access and natural lighting.', 'CONFIRMED'),
(4, 5, 3, 'Emily Davis', 'emily@realestate.com', '+1 (555) 876-5432', '2026-12-18', '03:00 PM - 03:45 PM', 'Would like to tour the balcony and fitness amenities.', 'PENDING');

INSERT INTO system_settings (setting_key, setting_value, description, category) VALUES
('site_name', 'EstateHub Real Estate', 'Name of the web application', 'GENERAL'),
('currency_symbol', '$', 'Currency symbol for rents and deposits', 'FINANCIAL'),
('contact_email', 'support@estatehub.com', 'System support email address', 'GENERAL'),
('service_fee_percent', '5.0', 'Service fee percentage for managers', 'FINANCIAL'),
('max_upload_size_mb', '10', 'Maximum photo upload size in Megabytes', 'SYSTEM'),
('maintenance_mode', 'false', 'Whether the system is in maintenance mode', 'SYSTEM');
