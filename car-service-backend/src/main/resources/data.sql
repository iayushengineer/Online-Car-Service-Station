-- Car Service Station - Sample Data
-- CORRECTED BCrypt hashes

-- First, clear existing data
DELETE FROM feedback;
DELETE FROM service_request;
DELETE FROM question;
DELETE FROM offer;
DELETE FROM stock;
DELETE FROM service_package;
DELETE FROM customer;
DELETE FROM employee;
DELETE FROM vendor;
DELETE FROM admin;
DELETE FROM users;
COMMIT;

-- Insert Users with PROPER BCrypt hashes
INSERT INTO users (email, password, first_name, last_name, role, user_type, active) VALUES
-- Admin User - CORRECT BCrypt hash for "Admin@123"
('admin@cs.com', '$2a$10$iZcDziGorF.Cnv/F8JuZ7O3rHvI9D1KxHZqj2YqEavFSDsddZN/86', 'System', 'Admin', 'ADMIN', 'ADMIN', 1),

-- Vendor User - CORRECT BCrypt hash for "Vendor@123"
('vendor@cs.com', '$2a$10$i7ZBrmGPt31KFhGv63HqA.qUW0NMCGMC/qUsIWTMr690SCW238v9G', 'AutoCare', 'Services', 'VENDOR', 'VENDOR', 1),

-- Employee User - CORRECT BCrypt hash for "Employee@123"
('employee@cs.com', '$2a$10$tqEXQxVKnOiuLfGJr8E5Te6S3Y77s4Q3T1zp4O4BZ6chRU2wWEWGu', 'Rajesh', 'Kumar', 'EMPLOYEE', 'EMPLOYEE', 1),

-- Customer User - CORRECT BCrypt hash for "Customer@123"
('customer@cs.com', '$2a$10$NluYnJz/s6K/qXoi2N7ibu5hQjzjtzDT5zs4w3RbrDASWA4dMuHiq', 'John', 'Doe', 'CUSTOMER', 'CUSTOMER', 1),
-- Second Customer User - Same hash
('customer2@cs.com', '$2a$10$NluYnJz/s6K/qXoi2N7ibu5hQjzjtzDT5zs4w3RbrDASWA4dMuHiq', 'Jane', 'Doe', 'CUSTOMER', 'CUSTOMER', 1);

-- Insert Admin Profile
INSERT INTO admin (user_id, name) 
SELECT id, 'System Administrator' FROM users WHERE email = 'admin@cs.com';

-- Insert Vendor Profile (latitude/longitude for map - Mumbai)
INSERT INTO vendor (user_id, name, address, contact, latitude, longitude) 
SELECT id, 'AutoCare Services', '123 Main Street, Mumbai', '9876543210', 19.0760, 72.8777 
FROM users WHERE email = 'vendor@cs.com';

-- Insert Employee Profile
INSERT INTO employee (user_id, name, birth_date, contact, address, vendor_id) 
SELECT u.id, 'Rajesh Kumar', '1990-05-15', '9876543211', '456 Employee St, Mumbai', v.id
FROM users u, vendor v 
WHERE u.email = 'employee@cs.com' AND v.user_id = (SELECT id FROM users WHERE email = 'vendor@cs.com');

-- Insert Customer Profile
INSERT INTO customer (user_id, name, birth_date, contact, address, employee_id) 
SELECT u.id, 'John Doe', '1985-03-25', '9123456789', '789 Customer Lane, Delhi', e.id
FROM users u, employee e
WHERE u.email = 'customer@cs.com' AND e.user_id = (SELECT id FROM users WHERE email = 'employee@cs.com');

-- Insert Second Customer Profile
INSERT INTO customer (user_id, name, birth_date, contact, address, employee_id) 
SELECT u.id, 'Jane Doe', '1990-08-10', '9876543212', '456 Another St, Mumbai', e.id
FROM users u, employee e
WHERE u.email = 'customer2@cs.com' AND e.user_id = (SELECT id FROM users WHERE email = 'employee@cs.com');

-- Insert Service Packages
INSERT INTO service_package (package_name, package_description, package_price, active) VALUES 
('Basic Service', 'Oil change, filter replacement, basic inspection', 2500.00, true),
('Premium Service', 'Complete service including engine tune-up, brake check', 5000.00, true),
('Full Service', 'Comprehensive service with all checks and replacements', 8000.00, true);

-- Insert Stock Items
INSERT INTO stock (item_name, description, price, quantity, category) VALUES 
('Engine Oil 5W-30', 'Synthetic engine oil', 899.00, 50, 'Oil'),
('Oil Filter', 'Premium oil filter', 299.00, 100, 'Filter'),
('Brake Pads', 'Ceramic brake pads', 1200.00, 20, 'Brakes');

COMMIT;