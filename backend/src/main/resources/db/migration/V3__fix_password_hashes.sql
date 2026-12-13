-- Fix BCrypt password hashes for sample users
-- This migration updates the incorrect hashes to the correct hash for "Password123!"

UPDATE users 
SET password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    updated_at = CURRENT_TIMESTAMP
WHERE email IN (
    'spandana.v@skgorganisers.com',
    'ananya.rao@skgorganisers.com',
    'rahul.hegde@skgorganisers.com',
    'kavya.kulkarni@skgorganisers.com'
);
