CREATE TABLE IF NOT EXISTS Mpa (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL CHECK (TRIM(name) <> '')
);

CREATE TABLE IF NOT EXISTS Films (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE CHECK (TRIM(name) <> ''),
    description VARCHAR(200),
    release_date DATE CHECK (release_date >= DATE '1895-12-28'),
    duration INTEGER CHECK (duration > 0),
    mpa_id BIGINT NOT NULL,
    FOREIGN KEY (mpa_id) REFERENCES Mpa(id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS Users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE CHECK (email LIKE '%@%'),
    login VARCHAR(50) NOT NULL UNIQUE  CHECK (login NOT LIKE '% %'),
    name VARCHAR(100),
    birthday DATE
);

CREATE TABLE IF NOT EXISTS FilmLike (
    film_id BIGINT,
    user_id BIGINT,
    PRIMARY KEY (film_id, user_id),
    FOREIGN KEY (film_id) REFERENCES Films(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES Users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Genre (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE CHECK (TRIM(name) <> '')
);

CREATE TABLE IF NOT EXISTS FilmGenre (
    film_id BIGINT,
    genre_id BIGINT,
    PRIMARY KEY (film_id, genre_id),
    FOREIGN KEY (film_id) REFERENCES Films(id) ON DELETE CASCADE,
    FOREIGN KEY (genre_id) REFERENCES Genre(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Friendship (
    user_id BIGINT,
    friend_id BIGINT,
    status VARCHAR(20) NOT NULL CHECK (status IN ('UNCONFIRMED', 'CONFIRMED')),
    PRIMARY KEY (user_id, friend_id),
    CHECK (user_id <> friend_id),
    FOREIGN KEY (user_id) REFERENCES Users(id) ON DELETE CASCADE,
    FOREIGN KEY (friend_id) REFERENCES Users(id) ON DELETE CASCADE
);