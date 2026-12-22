package com.example.filmorate.storage.db;

import com.example.filmorate.exception.FilmAlreadyExistException;
import com.example.filmorate.exception.FilmNotFoundException;
import com.example.filmorate.exception.UserAlreadyExistException;
import com.example.filmorate.exception.UserNotFoundException;
import com.example.filmorate.model.Film;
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
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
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
            .build();


    @Override
    public List<Film> findAll() {
        log.info("Запрос списка фильмов");
        List<Film> films = jdbcTemplate.query("SELECT * FROM films", filmRowMapper);
        log.info("Найдено фильмов: {}", films.size());
        return films;
    }

    @Override
    public Film create(Film film) {

        log.info("Создание нового фильма");

        String insertSql = "INSERT INTO films (name, description, release_date, duration) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        try {
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, film.getName());
                ps.setString(2, film.getDescription());
                ps.setObject(3, film.getRelease_date());
                ps.setInt(4, film.getDuration());
                return ps;
            }, keyHolder);

            Number key = keyHolder.getKey();
            if (key != null) {
                film.setId(key.longValue());
            }
            log.info("Добавлен фильм: {} c ID: {}", film.getName(), film.getId());
            return film;
        } catch (DuplicateKeyException e) {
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

        String updateSql = "UPDATE FILMS SET name = ?, description = ?, release_date = ?, duration = ? WHERE id = ?";
        int updated;
        try {
            updated = jdbcTemplate.update(updateSql,
                    film.getName(),
                    film.getDescription(),
                    film.getRelease_date(),
                    film.getDuration(),
                    id);
        } catch (DuplicateKeyException e) {
            throw new FilmAlreadyExistException("Фильм с таким именем уже существует");
        }

        if (updated == 0) {
            throw new UserNotFoundException("Фильм не найден: id=" + id);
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

        log.info("Запрос фильма с id={}", id);
        List<Film> films = jdbcTemplate.query("SELECT * FROM films WHERE id = ?", filmRowMapper, id);

        if (films.isEmpty()) {
            log.info("Фильм с id={} не найден", id);
            return Optional.empty();
        }

        log.info("Найден : id={}, name={}", films.get(0).getId(), films.get(0).getName());
        return Optional.of(films.get(0));
    }
}
