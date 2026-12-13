-- Update sample user passwords to known hash for "password"
UPDATE users 
SET password = '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
    updated_at = CURRENT_TIMESTAMP
WHERE email IN (
    'spandana.v@skgorganisers.com',
    'ananya.rao@skgorganisers.com',
    'rahul.hegde@skgorganisers.com',
    'kavya.kulkarni@skgorganisers.com'
);
