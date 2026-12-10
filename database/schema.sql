-- Tạo cơ sở dữ liệu cho app quản lý rạp phim (MySQL)
CREATE DATABASE IF NOT EXISTS cinema CHARACTER SET utf8mb4;
USE cinema;

-- Tài khoản đăng nhập
CREATE TABLE users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          ENUM('MANAGER', 'STAFF') NOT NULL DEFAULT 'STAFF',
    active        BOOLEAN NOT NULL DEFAULT TRUE
);

-- Phim
CREATE TABLE movies (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    title        VARCHAR(200) NOT NULL,
    genre        VARCHAR(100),
    duration_min INT NOT NULL,
    age_rating   VARCHAR(10),
    release_date DATE,
    status       VARCHAR(20) NOT NULL DEFAULT 'SHOWING'
);

-- Khách hàng
CREATE TABLE customers (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    phone     VARCHAR(15) UNIQUE,
    points    INT NOT NULL DEFAULT 0
);

-- Phòng chiếu
CREATE TABLE rooms (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(50) NOT NULL UNIQUE,
    row_count INT NOT NULL,
    col_count INT NOT NULL
);

-- Ghế trong từng phòng
CREATE TABLE seats (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    room_id     INT NOT NULL,
    row_label   CHAR(1) NOT NULL,
    seat_number INT NOT NULL,
    seat_type   VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    UNIQUE (room_id, row_label, seat_number),
    FOREIGN KEY (room_id) REFERENCES rooms(id)
);

-- Suất chiếu
CREATE TABLE showtimes (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    movie_id   INT NOT NULL,
    room_id    INT NOT NULL,
    start_time DATETIME NOT NULL,
    base_price DECIMAL(10,0) NOT NULL,
    FOREIGN KEY (movie_id) REFERENCES movies(id),
    FOREIGN KEY (room_id) REFERENCES rooms(id)
);

-- Bắp nước
CREATE TABLE products (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    price DECIMAL(10,0) NOT NULL,
    stock INT NOT NULL DEFAULT 0
);

-- Hóa đơn
CREATE TABLE invoices (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT NOT NULL,
    customer_id  INT NULL,
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(12,0) NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- Vé
CREATE TABLE tickets (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    invoice_id  INT NOT NULL,
    showtime_id INT NOT NULL,
    seat_id     INT NOT NULL,
    price       DECIMAL(10,0) NOT NULL,
    UNIQUE (showtime_id, seat_id),
    FOREIGN KEY (invoice_id) REFERENCES invoices(id),
    FOREIGN KEY (showtime_id) REFERENCES showtimes(id),
    FOREIGN KEY (seat_id) REFERENCES seats(id)
);

-- Bắp nước trong hóa đơn
CREATE TABLE invoice_items (
    invoice_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity   INT NOT NULL,
    unit_price DECIMAL(10,0) NOT NULL,
    PRIMARY KEY (invoice_id, product_id),
    FOREIGN KEY (invoice_id) REFERENCES invoices(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- Dữ liệu mẫu để thử
INSERT INTO movies (title, genre, duration_min, age_rating) VALUES
    ('Phim thử 1', 'Hài', 100, 'P'),
    ('Phim thử 2', 'Hành động', 120, 'T16');
