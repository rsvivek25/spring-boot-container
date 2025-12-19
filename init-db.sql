-- Database initialization script for Spring Container Demo
-- This script creates the users table

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(200) NOT NULL,
    full_name VARCHAR(200),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true
);

-- Create index on username for faster lookups
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);

-- Create index on email
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);

-- Create index on is_active
CREATE INDEX IF NOT EXISTS idx_users_is_active ON users(is_active);

-- Insert sample data
INSERT INTO users (username, email, full_name, is_active) 
VALUES 
    ('admin', 'admin@example.com', 'Admin User', true),
    ('john.doe', 'john.doe@example.com', 'John Doe', true),
    ('jane.smith', 'jane.smith@example.com', 'Jane Smith', true)
ON CONFLICT (username) DO NOTHING;

-- Display success message
DO $$
BEGIN
    RAISE NOTICE 'Database initialization completed successfully!';
END $$;
