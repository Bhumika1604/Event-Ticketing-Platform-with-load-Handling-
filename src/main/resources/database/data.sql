-- ============================================================================
-- EventTix — Event Ticketing System
-- Sample seed data (MySQL 8.x)
--
-- This script is idempotent: every row has an explicit primary key and uses
-- INSERT IGNORE, so re-running it (e.g. on every application restart) will
-- NOT create duplicates or throw errors once the rows already exist.
--
-- This file is auto-executed by Spring Boot on startup, right after
-- schema.sql (see spring.sql.init.data-locations in application.properties).
-- It can also be run manually:
--   mysql -u root -p event_ticketing_db < database/data.sql
--
-- Passwords below are BCrypt hashes (strength 10) generated for:
--   admin123  -> admin@eventticket.com
--   user123   -> user@eventticket.com
-- ============================================================================

USE event_ticketing_db;

-- ----------------------------------------------------------------------------
-- Default admin account + demo user account
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO users (id, name, email, password, phone, role, enabled, created_at) VALUES
(1, 'System Admin', 'admin@eventticket.com', '$2a$10$LOrpL5wTT4j5C75/lUfITO8Rz746VmO15Ev9AXudPAwth.CVF5XWy', '9999999999', 'ADMIN', TRUE, NOW()),
(2, 'Demo User',    'user@eventticket.com',  '$2a$10$7QtQ/89z0i/VVLs91Do0Mu2Y46miEVxp7Ya.la6CCMQHGLeSFvyru', '8888888888', 'USER',  TRUE, NOW());

-- ----------------------------------------------------------------------------
-- Categories
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO categories (id, name, description, icon) VALUES
(1, 'Music',        'Live concerts and music festivals',      'bi-music-note-beamed'),
(2, 'Sports',       'Sporting events and tournaments',        'bi-trophy'),
(3, 'Technology',   'Tech conferences and hackathons',        'bi-cpu'),
(4, 'Theatre',      'Drama, plays and stage performances',    'bi-masks'),
(5, 'Comedy',       'Stand-up comedy shows',                  'bi-emoji-laughing'),
(6, 'Food & Drink', 'Food festivals and tasting events',      'bi-cup-straw');

-- ----------------------------------------------------------------------------
-- Events (10 sample events across all categories, dates relative to today)
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO events
    (id, title, description, category_id, venue, city, event_date, event_time,
     price, total_tickets, available_tickets, image_url, active, version) VALUES

(1, 'Sunburn Music Festival',
    'India''s biggest electronic dance music festival featuring top international DJs, stunning stage design and an unforgettable night of music.',
    1, 'DY Patil Stadium', 'Mumbai', DATE_ADD(CURDATE(), INTERVAL 30 DAY), '18:00:00',
    2499.00, 500, 500, 'https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?w=800', TRUE, 0),

(2, 'Coldplay World Tour',
    'Experience Coldplay live in concert with breathtaking visuals, pyrotechnics and their greatest hits performed live.',
    1, 'Narendra Modi Stadium', 'Ahmedabad', DATE_ADD(CURDATE(), INTERVAL 45 DAY), '19:30:00',
    4999.00, 300, 300, 'https://images.unsplash.com/photo-1501281668745-f7f57925c3b4?w=800', TRUE, 0),

(3, 'IPL T20 Championship Final',
    'Watch the biggest cricket final of the season live with electrifying atmosphere and world-class cricketing action.',
    2, 'Wankhede Stadium', 'Mumbai', DATE_ADD(CURDATE(), INTERVAL 20 DAY), '19:00:00',
    3499.00, 400, 400, 'https://images.unsplash.com/photo-1531415074968-036ba1b575da?w=800', TRUE, 0),

(4, 'National Marathon 2026',
    'Join thousands of runners in the city''s biggest marathon event with categories for all skill levels.',
    2, 'Marine Drive', 'Mumbai', DATE_ADD(CURDATE(), INTERVAL 15 DAY), '06:00:00',
    799.00, 1000, 1000, 'https://images.unsplash.com/photo-1552674605-db6ffd4facb5?w=800', TRUE, 0),

(5, 'TechCrunch Disrupt Summit',
    'A gathering of the brightest minds in technology featuring keynotes, startup pitches and networking opportunities.',
    3, 'Bombay Exhibition Centre', 'Mumbai', DATE_ADD(CURDATE(), INTERVAL 25 DAY), '09:00:00',
    5999.00, 200, 200, 'https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=800', TRUE, 0),

(6, 'AI & Future Tech Hackathon',
    '48-hour hackathon bringing together developers, designers and innovators to build the next big AI product.',
    3, 'IIT Campus', 'Delhi', DATE_ADD(CURDATE(), INTERVAL 35 DAY), '08:00:00',
    999.00, 150, 150, 'https://images.unsplash.com/photo-1504384308090-c894fdcc538d?w=800', TRUE, 0),

(7, 'Hamlet - A Modern Retelling',
    'A gripping modern adaptation of Shakespeare''s classic tragedy performed by an award-winning theatre troupe.',
    4, 'Prithvi Theatre', 'Mumbai', DATE_ADD(CURDATE(), INTERVAL 10 DAY), '19:00:00',
    1299.00, 120, 120, 'https://images.unsplash.com/photo-1503095396549-807759245b35?w=800', TRUE, 0),

(8, 'Stand-Up Comedy Night with Zakir Khan',
    'An evening full of laughter with one of India''s most loved stand-up comedians performing his latest material.',
    5, 'Comedy Store', 'Bengaluru', DATE_ADD(CURDATE(), INTERVAL 12 DAY), '20:00:00',
    899.00, 250, 250, 'https://images.unsplash.com/photo-1585699324551-f6c309eedeca?w=800', TRUE, 0),

(9, 'Great Indian Food Festival',
    'A culinary journey through India''s diverse regional cuisines with live cooking stations and celebrity chefs.',
    6, 'Jio Garden', 'Mumbai', DATE_ADD(CURDATE(), INTERVAL 18 DAY), '12:00:00',
    599.00, 600, 600, 'https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=800', TRUE, 0),

(10, 'Craft Beer & Wine Expo',
    'Sample the finest craft beers and wines from across the country paired with gourmet food trucks.',
    6, 'Palace Grounds', 'Bengaluru', DATE_ADD(CURDATE(), INTERVAL 22 DAY), '17:00:00',
    1499.00, 350, 350, 'https://images.unsplash.com/photo-1600788886242-5c96aabe3757?w=800', TRUE, 0);
