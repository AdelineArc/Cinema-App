-- Part 1: users table (extracted from database/schema.sql)
CREATE TABLE users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          ENUM('MANAGER', 'STAFF') NOT NULL DEFAULT 'STAFF',
    active        BOOLEAN NOT NULL DEFAULT TRUE
);
