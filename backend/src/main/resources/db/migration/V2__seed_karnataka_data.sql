-- SKG Event Organisers - Seed data for Karnataka events and sample users
-- This migration is repeatable and uses BCrypt password hashes

-- ---------------------------------------------------------------------------
-- SAMPLE USERS (passwords are BCrypt hashes for "Password123!")
-- ---------------------------------------------------------------------------
-- Spandana V - Admin
INSERT INTO users (full_name, email, password, role, created_at, updated_at)
VALUES (
    'Spandana V',
    'spandana.v@skgorganisers.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    'ADMIN',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (email) DO NOTHING;

-- Ananya Rao - Customer
INSERT INTO users (full_name, email, password, role, created_at, updated_at)
VALUES (
    'Ananya Rao',
    'ananya.rao@skgorganisers.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    'CUSTOMER',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (email) DO NOTHING;

-- Rahul Hegde - Customer
INSERT INTO users (full_name, email, password, role, created_at, updated_at)
VALUES (
    'Rahul Hegde',
    'rahul.hegde@skgorganisers.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    'CUSTOMER',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (email) DO NOTHING;

-- Kavya Kulkarni - Customer
INSERT INTO users (full_name, email, password, role, created_at, updated_at)
VALUES (
    'Kavya Kulkarni',
    'kavya.kulkarni@skgorganisers.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    'CUSTOMER',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (email) DO NOTHING;

-- ---------------------------------------------------------------------------
-- KARNATAKA-BASED EVENTS
-- ---------------------------------------------------------------------------

-- Bengaluru Events
INSERT INTO events (event_code, name, description, venue, category, event_date, event_time, ticket_price, total_seats, available_seats, created_at, updated_at)
VALUES (
    'BLR-TECH-2027',
    'Bengaluru Tech Summit 2027',
    'Karnataka''s premier technology conference featuring AI, blockchain, and startup innovations. Network with industry leaders and attend hands-on workshops.',
    'Bangalore Palace, Bengaluru',
    'CONFERENCE',
    '2027-03-15 09:00:00',
    '09:00:00',
    2500.00,
    500,
    500,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (event_code) DO NOTHING;

INSERT INTO events (event_code, name, description, venue, category, event_date, event_time, ticket_price, total_seats, available_seats, created_at, updated_at)
VALUES (
    'BLR-MUSIC-2027',
    'Carnatic Night at Chowdiah',
    'An evening of classical Carnatic music featuring renowned artists from across Karnataka. Experience the rich musical heritage of the region.',
    'Chowdiah Memorial Hall, Bengaluru',
    'CONCERT',
    '2027-04-10 18:30:00',
    '18:30:00',
    800.00,
    300,
    300,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (event_code) DO NOTHING;

INSERT INTO events (event_code, name, description, venue, category, event_date, event_time, ticket_price, total_seats, available_seats, created_at, updated_at)
VALUES (
    'BLR-THEATRE-2027',
    'Rangashankara Theatre Festival',
    'A week-long celebration of Kannada and Indian theatre featuring plays, workshops, and interactive sessions with playwrights.',
    'Rangashankara, Bengaluru',
    'THEATRE',
    '2027-05-20 19:00:00',
    '19:00:00',
    600.00,
    200,
    200,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (event_code) DO NOTHING;

-- Mysuru Events
INSERT INTO events (event_code, name, description, venue, category, event_date, event_time, ticket_price, total_seats, available_seats, created_at, updated_at)
VALUES (
    'MYS-DASARA-2027',
    'Mysuru Dasara Cultural Extravaganza',
    'Experience the grandeur of Karnataka''s most famous festival with traditional dance performances, music, and cultural showcases.',
    'Mysore Palace Auditorium, Mysuru',
    'CULTURAL',
    '2027-10-15 17:00:00',
    '17:00:00',
    1500.00,
    1000,
    1000,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (event_code) DO NOTHING;

INSERT INTO events (event_code, name, description, venue, category, event_date, event_time, ticket_price, total_seats, available_seats, created_at, updated_at)
VALUES (
    'MYS-YOGA-2027',
    'International Yoga Day Celebration',
    'Join thousands of yoga enthusiasts for a mass yoga session at the historic Kukkarahalli Lake. Open to all skill levels.',
    'Kukkarahalli Lake, Mysuru',
    'SPORTS',
    '2027-06-21 06:00:00',
    '06:00:00',
    200.00,
    2000,
    2000,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (event_code) DO NOTHING;

-- Hubballi-Dharwad Events
INSERT INTO events (event_code, name, description, venue, category, event_date, event_time, ticket_price, total_seats, available_seats, created_at, updated_at)
VALUES (
    'HBL-HINDI-2027',
    'All India Hindi Literary Meet',
    'A gathering of Hindi writers, poets, and scholars from North Karnataka and beyond. Includes book launches and readings.',
    'Karnataka College, Dharwad',
    'LITERARY',
    '2027-02-28 10:00:00',
    '10:00:00',
    400.00,
    250,
    250,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (event_code) DO NOTHING;

INSERT INTO events (event_code, name, description, venue, category, event_date, event_time, ticket_price, total_seats, available_seats, created_at, updated_at)
VALUES (
    'HBL-AGRI-2027',
    'North Karnataka Agricultural Expo',
    'Showcase of modern farming techniques, organic farming practices, and agricultural innovations specific to the region.',
    'Nehru Stadium, Hubballi',
    'EXHIBITION',
    '2027-01-20 09:00:00',
    '09:00:00',
    150.00,
    1500,
    1500,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (event_code) DO NOTHING;

-- Mangaluru Events
INSERT INTO events (event_code, name, description, venue, category, event_date, event_time, ticket_price, total_seats, available_seats, created_at, updated_at)
VALUES (
    'MNG-YAKSHAGANA-2027',
    'Yakshagana Utsav',
    'Traditional Yakshagana performance featuring the art form''s vibrant costumes, makeup, and storytelling from coastal Karnataka.',
    'Town Hall, Mangaluru',
    'CULTURAL',
    '2027-08-12 19:30:00',
    '19:30:00',
    500.00,
    400,
    400,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (event_code) DO NOTHING;

INSERT INTO events (event_code, name, description, venue, category, event_date, event_time, ticket_price, total_seats, available_seats, created_at, updated_at)
VALUES (
    'MNG-FOOD-2027',
    'Coastal Food Festival',
    'Savor the authentic cuisine of Karnataka''s coast - fish curry, neer dosa, ghee roast, and more from renowned local chefs.',
    'PVS Beedi Complex, Mangaluru',
    'FOOD',
    '2027-07-08 11:00:00',
    '11:00:00',
    350.00,
    600,
    600,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (event_code) DO NOTHING;

-- Udupi Events
INSERT INTO events (event_code, name, description, venue, category, event_date, event_time, ticket_price, total_seats, available_seats, created_at, updated_at)
VALUES (
    'UDP-KRISHNA-2027',
    'Sri Krishna Janmashtami Celebration',
    'Traditional celebration of Lord Krishna''s birth with Vedic chants, bhajans, and prasadam distribution at the historic Krishna Math.',
    'Sri Krishna Math, Udupi',
    'RELIGIOUS',
    '2027-08-19 04:00:00',
    '04:00:00',
    100.00,
    3000,
    3000,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (event_code) DO NOTHING;

INSERT INTO events (event_code, name, description, venue, category, event_date, event_time, ticket_price, total_seats, available_seats, created_at, updated_at)
VALUES (
    'UDP-ART-2027',
    'Udupi Art and Craft Fair',
    'Handicrafts, paintings, and traditional art from artisans across the Udupi region. Support local artists and take home unique souvenirs.',
    'Rajangana, Udupi',
    'EXHIBITION',
    '2027-09-05 10:00:00',
    '10:00:00',
    100.00,
    800,
    800,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (event_code) DO NOTHING;

-- Belagavi Events
INSERT INTO events (event_code, name, description, venue, category, event_date, event_time, ticket_price, total_seats, available_seats, created_at, updated_at)
VALUES (
    'BLG-KIT-2027',
    'Karnataka IT Fair',
    'Technology exhibition featuring startups, IT companies, and educational institutions from North Karnataka.',
    'KLE Dr. PRMS Science College, Belagavi',
    'EXHIBITION',
    '2027-03-25 09:30:00',
    '09:30:00',
    300.00,
    700,
    700,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (event_code) DO NOTHING;

INSERT INTO events (event_code, name, description, venue, category, event_date, event_time, ticket_price, total_seats, available_seats, created_at, updated_at)
VALUES (
    'BLG-MUSIC-2027',
    'Sugama Sangeetha Sandarsha',
    'A tribute to Kannada light music featuring performances by local artists and renowned Sugama Sangeetha singers.',
    'Sardar High School Ground, Belagavi',
    'CONCERT',
    '2027-11-18 18:00:00',
    '18:00:00',
    450.00,
    1200,
    1200,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (event_code) DO NOTHING;
