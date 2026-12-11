-- Part 3: rooms, seats & showtimes tables (extracted from database/schema.sql)
CREATE TABLE rooms (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(50) NOT NULL UNIQUE,
    row_count INT NOT NULL,
    col_count INT NOT NULL
);

CREATE TABLE seats (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    room_id     INT NOT NULL,
    row_label   CHAR(1) NOT NULL,
    seat_number INT NOT NULL,
    seat_type   VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    UNIQUE (room_id, row_label, seat_number),
    FOREIGN KEY (room_id) REFERENCES rooms(id)
);

CREATE TABLE showtimes (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    movie_id   INT NOT NULL,
    room_id    INT NOT NULL,
    start_time DATETIME NOT NULL,
    base_price DECIMAL(10,0) NOT NULL,
    FOREIGN KEY (movie_id) REFERENCES movies(id),
    FOREIGN KEY (room_id) REFERENCES rooms(id)
);
