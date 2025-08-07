-- Add a technician user for testing
-- Password is 'tech123' (same hash as test123)
INSERT INTO users (username, email, password_hash, first_name, last_name, role, is_active, created_at, updated_at) 
VALUES (
    'technicien', 
    'technicien@onda.com', 
    '$2a$10$qd2HTmUbSWAQRI/RP5KyhuaC/XgCMZOauf2lq6juqQJV1beT.SG', 
    'Tech', 
    'User', 
    'TECHNICIAN', 
    1, 
    NOW(), 
    NOW()
);

-- Verify the user was created
SELECT id, username, email, role, is_active FROM users WHERE username = 'technicien';
