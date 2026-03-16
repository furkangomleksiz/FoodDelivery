-- Insert demo user
-- Email: demo@example.com
-- Password: password123
-- (BCrypt hash of 'password123' with strength 10)
INSERT INTO users (id, email, password, full_name, role, enabled, created_at) VALUES
('550e8400-e29b-41d4-a716-446655440000', 'demo@example.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'Demo User', 'CUSTOMER', true, NOW());
