-- ============================================================================
-- EventTix — Event Ticketing System
-- Database schema (MySQL 8.x)
--
-- This script is idempotent: it can be re-run safely on every application
-- startup (CREATE TABLE IF NOT EXISTS). It exactly mirrors the JPA entity
-- mappings in com.eventticket.entity.*
--
-- This file is auto-executed by Spring Boot on startup
-- (see spring.sql.init.schema-locations in application.properties).
-- It can also be run manually:
--   mysql -u root -p < database/schema.sql
-- ============================================================================

CREATE DATABASE IF NOT EXISTS event_ticketing_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE event_ticketing_db;

-- ----------------------------------------------------------------------------
-- Table: users
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    email       VARCHAR(150)  NOT NULL,
    password    VARCHAR(255)  NOT NULL,
    phone       VARCHAR(20),
    role        VARCHAR(20)   NOT NULL DEFAULT 'USER',
    enabled     BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at  DATETIME      NOT NULL,
    CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table: categories
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS categories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    description VARCHAR(500),
    icon        VARCHAR(50)   DEFAULT 'bi-tag',
    CONSTRAINT uk_categories_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table: events
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS events (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    title              VARCHAR(200)   NOT NULL,
    description        TEXT           NOT NULL,
    category_id        BIGINT         NOT NULL,
    venue              VARCHAR(200)   NOT NULL,
    city               VARCHAR(100)   NOT NULL,
    event_date         DATE           NOT NULL,
    event_time         TIME           NOT NULL,
    price              DECIMAL(10,2)  NOT NULL,
    total_tickets      INT            NOT NULL,
    available_tickets  INT            NOT NULL,
    image_url          VARCHAR(500),
    active             BOOLEAN        NOT NULL DEFAULT TRUE,
    version            BIGINT         NOT NULL DEFAULT 0,
    CONSTRAINT fk_events_category FOREIGN KEY (category_id) REFERENCES categories(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_events_city (city),
    INDEX idx_events_date (event_date),
    INDEX idx_events_active (active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table: bookings
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS bookings (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_reference   VARCHAR(40)    NOT NULL,
    user_id             BIGINT         NOT NULL,
    event_id            BIGINT         NOT NULL,
    quantity            INT            NOT NULL,
    total_amount        DECIMAL(10,2)  NOT NULL,
    status              VARCHAR(20)    NOT NULL DEFAULT 'PENDING',
    booking_date        DATETIME       NOT NULL,
    CONSTRAINT uk_bookings_reference UNIQUE (booking_reference),
    CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_bookings_event FOREIGN KEY (event_id) REFERENCES events(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_bookings_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table: payments
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS payments (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id            BIGINT         NOT NULL,
    amount                DECIMAL(10,2)  NOT NULL,
    razorpay_order_id     VARCHAR(100),
    razorpay_payment_id   VARCHAR(100),
    razorpay_signature    VARCHAR(300),
    method                VARCHAR(30),
    status                VARCHAR(20)    NOT NULL DEFAULT 'CREATED',
    payment_date          DATETIME       NOT NULL,
    CONSTRAINT uk_payments_booking UNIQUE (booking_id),
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES bookings(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SELECT * FROM users;
SELECT * FROM bookings;
SELECT * FROM events;
SELECT * FROM payments;
SELECT id, title, available_tickets
FROM events;
