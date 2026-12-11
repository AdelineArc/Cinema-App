-- Part 2: movies & customers tables (extracted from database/schema.sql)
CREATE TABLE movies (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    title        VARCHAR(200) NOT NULL,
    genre        VARCHAR(100),
    duration_min INT NOT NULL,
    age_rating   VARCHAR(10),
    release_date DATE,
    status       VARCHAR(20) NOT NULL DEFAULT 'SHOWING'
);

CREATE TABLE customers (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    phone     VARCHAR(15) UNIQUE,
    points    INT NOT NULL DEFAULT 0
);
