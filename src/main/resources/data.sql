INSERT INTO Mpa (id, name)
SELECT v.id, v.name
FROM (VALUES
          (1, 'G'),
          (2, 'PG'),
          (3, 'PG-13'),
          (4, 'R'),
          (5, 'NC-17')
         ) AS v(id, name)
WHERE NOT EXISTS (SELECT 1 FROM Mpa);

INSERT INTO Films (id, name, description, release_date, duration, mpa_id)
SELECT v.id, v.name, v.description,
       v.release_date, v.duration, v.mpa_id
FROM (VALUES (1, 'Титаник', 'Корабль тонет, любовь побеждает', DATE '1997-12-19', 194, 3),
             (2, 'Начало', 'Сон во сне, нужно проснуться', DATE '2010-07-16', 148, 3),
             (3, 'Дюна', 'Песок, специи и пророчество', DATE '2021-10-22', 155, 3),
             (4, 'Матрица', 'Красная таблетка или синяя', DATE '1999-03-31', 136, 4),
             (5, 'Драйв', 'Тихий водитель, громкий финал', DATE '2011-09-16', 100, 4),
             (6, 'Бэтмен', 'Тёмный рыцарь Готэма', DATE '1989-06-23', 126, 2),
             (7, 'Оно', 'Клоун, который не любит детей', DATE '2017-09-08', 135, 5),
             (8, 'ВАЛЛ-И', 'Мультфильм про роботов', DATE '2008-06-21', 98, 1),
             (9, 'Аватар', 'Синие люди и священное дерево', DATE '2009-12-18', 162, 2)
         ) as v(id, name, description, release_date, duration, mpa_id)
WHERE NOT EXISTS (SELECT 1 FROM Films);

INSERT INTO Users(id, email, login, name, birthday)
SELECT v.id, v.email, v.login, v.name, v.birthday
FROM (VALUES (1, 'bob@mail.com', 'Bobby', 'Bob Stivenson', DATE'1990-01-01'),
             (2, 'Jo12@mail.com', 'Jonny', 'Jonny', DATE'1995-05-05'),
             (3, 'Alecsandor@mail.com', 'Mrs._Jo', 'Aleksandr Belov', DATE'1993-12-01'),
             (4, 'Stivenson@mail.com', 'Stivenson', 'Stiv Rodger', DATE'1990-10-01'),
             (5, 'ya@mail.com', 'Yummy', 'Yummy', DATE'1995-11-01'),
             (6, 'test@mail.com', 'Rodger', 'Rodher', DATE'2000-10-12')
    ) as v(id, email, login, name, birthday)
WHERE NOT EXISTS (SELECT 1 FROM Users);

INSERT INTO FilmLike(film_id, user_id)
SELECT v.film_id, v.user_id
FROM (VALUES (1, 2),
             (2, 5),
             (3, 2),
             (4, 6),
             (5, 3)
             ) as v(film_id, user_id)
WHERE NOT EXISTS (SELECT 1 FROM FilmLike);

INSERT INTO Genre(id, name)
SELECT v.id, v.name
FROM (VALUES (1, 'Comedy'),
             (2, 'Drama'),
             (3, 'Animated'),
             (4, 'Thriller'),
             (5, 'Documentary'),
             (6, 'Action')
    ) as v(id, name)
WHERE NOT EXISTS (SELECT 1 FROM Genre);

INSERT INTO FilmGenre(film_id, genre_id)
SELECT v.film_id, v.genre_id
FROM (VALUES (1, 2),
             (2, 4),
             (2, 2),
             (3, 4),
             (3, 6),
             (4, 6),
             (5, 1),
             (5, 6),
             (6, 6),
             (8, 1),
             (8, 3),
             (9, 4),
             (9, 6)
         ) as v(film_id, genre_id)
WHERE NOT EXISTS (SELECT 1 FROM FilmGenre);

INSERT INTO Friendship(user_id, friend_id, status)
SELECT v.user_id, v.friend_id, v.status
FROM (VALUES (1, 2, 'UNCONFIRMED'),
             (1, 3, 'UNCONFIRMED'),
             (2, 4, 'CONFIRMED'),
             (4, 2, 'CONFIRMED'),
             (3, 5, 'UNCONFIRMED'),
             (3,6, 'CONFIRMED'),
             (6, 3, 'CONFIRMED')
         ) as v(user_id, friend_id, status)
WHERE NOT EXISTS (SELECT 1 FROM Friendship);

ALTER TABLE Films ALTER COLUMN id RESTART WITH 10;
ALTER TABLE Users ALTER COLUMN id RESTART WITH 7;
ALTER TABLE Genre ALTER COLUMN id RESTART WITH 7;
ALTER TABLE Mpa ALTER COLUMN id RESTART WITH 6;