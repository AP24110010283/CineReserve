-- CineSeat SQLite Relational Database Schema
-- Advanced Java Application Development

PRAGMA foreign_keys = ON;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name TEXT NOT NULL,
    username TEXT NOT NULL UNIQUE,
    email TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    role TEXT NOT NULL DEFAULT 'CUSTOMER',  -- 'CUSTOMER', 'ADMIN'
    created_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- 2. Movies Table
CREATE TABLE IF NOT EXISTS movies (
    movie_id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT,
    genre TEXT NOT NULL,
    language TEXT NOT NULL,
    duration INTEGER NOT NULL,            -- Duration in minutes
    release_date TEXT NOT NULL,           -- YYYY-MM-DD
    poster_path TEXT,                     -- Path to image or icon resource
    backdrop_path TEXT,                   -- Path to cinematic backdrop image
    rating REAL NOT NULL DEFAULT 8.0,     -- Rating e.g. 8.8
    release_year INTEGER NOT NULL DEFAULT 2024, -- Year e.g. 2014
    cast_members TEXT,                    -- Main cast list
    status TEXT NOT NULL DEFAULT 'NOW_SHOWING' -- 'NOW_SHOWING', 'UPCOMING'
);

-- 3. Cinemas Table
CREATE TABLE IF NOT EXISTS cinemas (
    cinema_id INTEGER PRIMARY KEY AUTOINCREMENT,
    cinema_name TEXT NOT NULL,
    location TEXT NOT NULL
);

-- 4. Screens Table
CREATE TABLE IF NOT EXISTS screens (
    screen_id INTEGER PRIMARY KEY AUTOINCREMENT,
    cinema_id INTEGER NOT NULL,
    screen_name TEXT NOT NULL,
    total_rows INTEGER NOT NULL DEFAULT 12,
    seats_per_row INTEGER NOT NULL DEFAULT 12,
    screen_width REAL NOT NULL DEFAULT 16.0,  -- Screen width in meters
    screen_height REAL NOT NULL DEFAULT 7.0,  -- Screen height in meters
    screen_depth REAL NOT NULL DEFAULT 22.0,  -- Distance to rear wall in meters
    FOREIGN KEY (cinema_id) REFERENCES cinemas(cinema_id) ON DELETE CASCADE
);

-- 5. Seats Table
CREATE TABLE IF NOT EXISTS seats (
    seat_id INTEGER PRIMARY KEY AUTOINCREMENT,
    screen_id INTEGER NOT NULL,
    row_label TEXT NOT NULL,               -- 'A' through 'L'
    seat_number INTEGER NOT NULL,          -- 1 through 12
    seat_category TEXT NOT NULL,           -- 'PREMIUM', 'REGULAR', 'ECONOMY'
    price REAL NOT NULL,                   -- e.g. 300.0, 220.0, 160.0
    x_coordinate REAL NOT NULL,            -- Lateral offset from center (-X to +X)
    y_coordinate REAL NOT NULL,            -- Distance from screen (depth in meters)
    FOREIGN KEY (screen_id) REFERENCES screens(screen_id) ON DELETE CASCADE,
    UNIQUE (screen_id, row_label, seat_number)
);

-- 6. Shows Table
CREATE TABLE IF NOT EXISTS shows (
    show_id INTEGER PRIMARY KEY AUTOINCREMENT,
    movie_id INTEGER NOT NULL,
    screen_id INTEGER NOT NULL,
    show_date TEXT NOT NULL,               -- 'YYYY-MM-DD'
    start_time TEXT NOT NULL,              -- 'HH:MM'
    status TEXT NOT NULL DEFAULT 'ACTIVE', -- 'ACTIVE', 'CANCELLED', 'COMPLETED'
    FOREIGN KEY (movie_id) REFERENCES movies(movie_id) ON DELETE CASCADE,
    FOREIGN KEY (screen_id) REFERENCES screens(screen_id) ON DELETE CASCADE
);

-- 7. Bookings Table
CREATE TABLE IF NOT EXISTS bookings (
    booking_id INTEGER PRIMARY KEY AUTOINCREMENT,
    booking_reference TEXT NOT NULL UNIQUE,-- e.g. 'CS-20261104-ABCD'
    user_id INTEGER NOT NULL,
    show_id INTEGER NOT NULL,
    total_amount REAL NOT NULL,
    booking_time TEXT NOT NULL DEFAULT (datetime('now')),
    status TEXT NOT NULL DEFAULT 'CONFIRMED', -- 'CONFIRMED', 'CANCELLED'
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE RESTRICT,
    FOREIGN KEY (show_id) REFERENCES shows(show_id) ON DELETE RESTRICT
);

-- 8. Booking Seats Table
CREATE TABLE IF NOT EXISTS booking_seats (
    booking_seat_id INTEGER PRIMARY KEY AUTOINCREMENT,
    booking_id INTEGER NOT NULL,
    show_id INTEGER NOT NULL,
    seat_id INTEGER NOT NULL,
    seat_price REAL NOT NULL,
    status TEXT NOT NULL DEFAULT 'CONFIRMED', -- 'CONFIRMED', 'CANCELLED'
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE,
    FOREIGN KEY (show_id) REFERENCES shows(show_id) ON DELETE RESTRICT,
    FOREIGN KEY (seat_id) REFERENCES seats(seat_id) ON DELETE RESTRICT
);

-- Indexes for performance
CREATE INDEX IF NOT EXISTS idx_seats_screen ON seats(screen_id);
CREATE INDEX IF NOT EXISTS idx_shows_lookup ON shows(movie_id, show_date);
CREATE INDEX IF NOT EXISTS idx_booking_user ON bookings(user_id);
CREATE INDEX IF NOT EXISTS idx_booking_show ON bookings(show_id);
CREATE INDEX IF NOT EXISTS idx_booking_seats_lookup ON booking_seats(show_id, seat_id);

-- MANDATORY UNIQUE PARTIAL INDEX (PRD §8.5 & §10.8):
-- Prevents duplicate confirmed reservations for the same show and seat at the database level.
CREATE UNIQUE INDEX IF NOT EXISTS idx_unique_active_seat_booking 
ON booking_seats(show_id, seat_id) 
WHERE status = 'CONFIRMED';

