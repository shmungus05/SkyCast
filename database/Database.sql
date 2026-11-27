-- Create database
CREATE DATABASE IF NOT EXISTS WeatherDonation;
USE WeatherDonation;

-- ==========================
-- Users table
-- ==========================
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) NOT NULL,
    password VARCHAR(100) NOT NULL,
    role ENUM('admin','user') NOT NULL,
    city VARCHAR(100) DEFAULT NULL
);

-- Default admin with a city
INSERT INTO users (username, email, password, role, city)
VALUES ('admin', 'admin@gmail.com', 'admin123', 'admin', 'Yangon')
ON DUPLICATE KEY UPDATE email=VALUES(email), password=VALUES(password), role=VALUES(role), city=VALUES(city);

-- ==========================
-- Places table
-- ==========================
CREATE TABLE IF NOT EXISTS places (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    image_url VARCHAR(255) DEFAULT NULL
);

-- ==========================
-- History Donations
-- ==========================
CREATE TABLE IF NOT EXISTS history_donations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    place_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    donated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (place_id) REFERENCES places(id) ON DELETE CASCADE
);

-- ==========================
-- Admin Settings for email time
-- ==========================
CREATE TABLE IF NOT EXISTS admin_settings (
    id INT PRIMARY KEY,
    email_time TIME NOT NULL DEFAULT '06:00:00'
);

INSERT INTO admin_settings (id, email_time)
VALUES (1, '06:00:00')
ON DUPLICATE KEY UPDATE email_time=VALUES(email_time);

-- ==========================
-- User Suggestions table
-- ==========================
CREATE TABLE IF NOT EXISTS suggestion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    send_time DATETIME DEFAULT CURRENT_TIMESTAMP
);
