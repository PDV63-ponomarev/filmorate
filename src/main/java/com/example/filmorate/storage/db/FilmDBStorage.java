package com.example.filmorate.storage.db;

import com.example.filmorate.exception.FilmAlreadyExistException;
import com.example.filmorate.exception.FilmNotFoundException;
import com.example.filmorate.exception.UserNotFoundException;
import com.example.filmorate.model.Film;
import com.example.filmorate.model.Genre;
import com.example.filmorate.model.Mpa;
import com.example.filmorate.model.User;
import com.example.filmorate.storage.FilmStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class FilmDBStorage implements FilmStorage {

    private final Logger log = LoggerFactory.getLogger(FilmDBStorage.class);

    private final JdbcTemplate jdbcTemplate;

    public FilmDBStorage(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate=jdbcTemplate;
    }

    private final RowMapper<Film> filmRowMapper = (rs, rowNum) -> Film.builder()
            .id(rs.getLong("id"))
            .name(rs.getString("name"))
            .description(rs.getString("description"))
            .release_date(rs.getObject("release_date", LocalDate.class))
            .duration(rs.getInt("duration"))
            .mpa(Mpa.builder()
                    .id(rs.getLong("mpa_id"))
                    .name(rs.getString("mpa_name"))
                    .build())
            .build();


    @Override
    public List<Film> findAll() {
        log.info("Запрос списка фильмов");
        String sql = "SELECT f.id, f.name, f.description, f.release_date, f.duration,\n" +
                "       m.id AS mpa_id, m.name AS mpa_name\n" +
                "FROM Films f\n" +
                "JOIN Mpa m ON f.mpa_id = m.id";
        List<Film> films = jdbcTemplate.query(sql, filmRowMapper);
        log.info("Найдено фильмов: {}", films.size());
        films.forEach(this::fillGenres);
        films.forEach(this::fillLikes);
        return films;
    }

    @Override
    public Film create(Film film) {

        log.info("Создание нового фильма");

        String insertSql = "INSERT INTO Films (name, description, release_date, duration, mpa_id) " +
                "VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        try {
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, film.getName());
                ps.setString(2, film.getDescription());
                ps.setObject(3, film.getRelease_date());
                ps.setInt(4, film.getDuration());
                ps.setLong(5, film.getMpa().getId());
                return ps;
            }, keyHolder);

            Number key = keyHolder.getKey();
            if (key != null) {
                film.setId(key.longValue());
            }

            // Сохранение жанра
            if (film.getGenres() != null) {
                for (Genre genre : film.getGenres()) {
                    jdbcTemplate.update(
                            "INSERT INTO FilmGenre (film_id, genre_id) VALUES (?, ?)",
                            film.getId(), genre.getId());
                }
            }

            log.info("Добавлен фильм: {} c ID: {}", film.getName(), film.getId());
            return film;
        } catch (DuplicateKeyException e) {
            log.error("DuplicateKeyException: {}", e.getMessage());
            throw new FilmAlreadyExistException("Фильм с таким именем уже существует");
        }
    }

    @Override
    public Film update(Film film) {

        log.info("Редактирование фильма с id={}", film.getId());

        if (film.getId() == null) {
            throw new FilmNotFoundException("Id должен быть указан");
        }
        long id = film.getId();

        String updateSql = "UPDATE Films SET name = ?, description = ?, release_date = ?, duration = ?, mpa_id = ?" +
                " WHERE id = ?";
        int updated;
        try {
            updated = jdbcTemplate.update(updateSql,
                    film.getName(),
                    film.getDescription(),
                    film.getRelease_date(),
                    film.getDuration(),
                    film.getMpa().getId(),
                    id);
        } catch (DuplicateKeyException e) {
            throw new FilmAlreadyExistException("Фильм с таким именем уже существует");
        }

        if (updated == 0) {
            throw new FilmNotFoundException("Фильм не найден: id=" + id);
        }

        // перезапись жанров: удалить старые, вставить новые
        jdbcTemplate.update("DELETE FROM FilmGenre WHERE film_id = ?", id);
        if (film.getGenres() != null) {
            for (Genre genre : film.getGenres()) {
                jdbcTemplate.update(
                        "INSERT INTO FilmGenre (film_id, genre_id) VALUES (?, ?)",
                        id, genre.getId());
            }
        }

        log.info("Обновлён фильм: id={}, name={}", id, film.getName());
        return film;
    }

    @Override
    public void delete(Long id) {
        log.info("Удаление фильма с id={}", id);

        int deleted = jdbcTemplate.update("DELETE FROM films WHERE id = ?", id);

        if (deleted == 0) {
            throw new FilmNotFoundException("Фильм с id=" + id + " не найден");
        }

        log.info("Удалён фильм с id={}", id);
    }

    @Override
    public Optional<Film> findById(Long id) {

        String sql = "SELECT f.id, f.name, f.description, f.release_date, f.duration, " +
                "m.id AS mpa_id, m.name AS mpa_name " +
                "FROM Films f JOIN Mpa m ON f.mpa_id = m.id WHERE f.id = ?";
        log.info("Запрос фильма с id={}", id);
        List<Film> films = jdbcTemplate.query(sql, filmRowMapper, id);

        if (films.isEmpty()) {
            log.info("Фильм с id={} не найден", id);
            return Optional.empty();
        }

        log.info("Найден : id={}, name={}", films.get(0).getId(), films.get(0).getName());
        Film film = films.get(0);
        fillGenres(film);
        fillLikes(film);
        return Optional.of(film);
    }

    @Override
    public void addLike(long filmId, long userId) {
        String sql = "INSERT INTO FilmLike (film_id, user_id) VALUES (?, ?)";
        try {
            jdbcTemplate.update(sql, filmId, userId);
        } catch (DuplicateKeyException e) {
            // лайк уже стоит — по ТЗ это не ошибка, просто игнорируем
            log.info("Лайк уже существует: filmId={}, userId={}", filmId, userId);
        }
    }

    @Override
    public void removeLike(long filmId, long userId) {
        String sql = "DELETE FROM FilmLike WHERE film_id = ? AND user_id = ?";
        int deleted = jdbcTemplate.update(sql, filmId, userId);
        if (deleted == 0) {
            log.info("Лайк не найден: filmId={}, userId={}", filmId, userId);
        }
    }

    @Override
    public List<Film> getPopular(int count) {
        String sql = "SELECT f.id, f.name, f.description, f.release_date, f.duration, " +
                "m.id AS mpa_id, m.name AS mpa_name, COUNT(fl.user_id) AS likes_count " +
                "FROM Films f " +
                "JOIN Mpa m ON f.mpa_id = m.id " +
                "LEFT JOIN FilmLike fl ON fl.film_id = f.id " +
                "GROUP BY f.id, f.name, f.description, f.release_date, f.duration, m.id, m.name " +
                "ORDER BY likes_count DESC " +
                "LIMIT ?";
        return jdbcTemplate.query(sql, filmRowMapper, count);
    }

    private void fillGenres(Film film) {
        String sql = "SELECT g.id, g.name FROM Genre g " +
                "JOIN FilmGenre fg ON fg.genre_id = g.id " +
                "WHERE fg.film_id = ?";
        List<Genre> genres = jdbcTemplate.query(sql, (rs, rn) -> Genre.builder()
                .id(rs.getLong("id"))
                .name(rs.getString("name"))
                .build(), film.getId());
        film.setGenres(new HashSet<>(genres));
    }

    private void fillLikes(Film film) {
        String sql = "SELECT user_id FROM FilmLike WHERE film_id = ?";
        List<Long> likes = jdbcTemplate.query(sql,
                (rs, rn) -> rs.getLong("user_id"), film.getId());
        film.setLikes(new HashSet<>(likes));
    }
}
