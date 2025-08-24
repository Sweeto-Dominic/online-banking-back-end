-- Robust Data Initialization Script
-- This script handles existing data and prevents conflicts

-- Initialize roles only if they don't exist
MERGE INTO roles (role_id, role_name, description) KEY(role_name) VALUES (1, 'ADMIN', 'Administrator with full access');
MERGE INTO roles (role_id, role_name, description) KEY(role_name) VALUES (2, 'EMPLOYEE', 'Employee with limited access');
MERGE INTO roles (role_id, role_name, description) KEY(role_name) VALUES (3, 'CUSTOMER', 'Customer with basic access');

-- Create default admin user only if it doesn't exist
-- Using MERGE with username as the key to prevent duplicates
MERGE INTO users (username, password, first_name, last_name, email, phone, role_id, is_active, created_at) 
KEY(username) VALUES ('admin', 'admin123', 'Admin', 'User', 'admin@bank.com', '1234567890', 1, true, CURRENT_TIMESTAMP);

-- Create default employee user only if it doesn't exist
MERGE INTO users (username, password, first_name, last_name, email, phone, role_id, is_active, created_at) 
KEY(username) VALUES ('employee', 'password', 'Default', 'Employee', 'employee@bank.com', '1234567891', 2, true, CURRENT_TIMESTAMP);

-- Create default customer user only if it doesn't exist
MERGE INTO users (username, password, first_name, last_name, email, phone, role_id, is_active, created_at) 
KEY(username) VALUES ('customer', 'password', 'Default', 'Customer', 'customer@bank.com', '1234567892', 3, true, CURRENT_TIMESTAMP);

-- Note: audit_logs table already exists in the database
-- Sample audit log data is already present
