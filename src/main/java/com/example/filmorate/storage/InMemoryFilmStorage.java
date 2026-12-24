package com.example.filmorate.storage;

import com.example.filmorate.exception.FilmAlreadyExistException;
import com.example.filmorate.exception.FilmNotFoundException;
import com.example.filmorate.model.Film;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class InMemoryFilmStorage implements FilmStorage{
    private final Map<Long, Film> films = new HashMap<>();
    private long nextId = 1;

    @Override
    public Film update(Film film) {
        // 1. Проверяем, что id передан и такой фильм существует
        if (film.getId() == null) { // если id в модели типа Integer (рекомендуется)
            throw new FilmNotFoundException("Id должен быть указан");
        }
        long id = film.getId();

        log.info("PUT. Редактирование фильма с ид: {}", id);

        Film existing = films.get(id);
        if (existing == null) {
            throw new FilmNotFoundException("Фильм не найден: id=" + id);
        }

        // 2. Уникальность имени
        boolean nameExist = films.values().stream()
                .filter(u -> u.getId() != id)   // исключаем самого себя
                .anyMatch(u -> u.getName().equalsIgnoreCase(film.getName()));
        if (nameExist) {
            throw new FilmAlreadyExistException("Название фильма уже занято: " + film.getName());
        }

        // 3. id неизменяем — берём из пути, игнорируя то, что пришло в теле
        film.setId(id);

        // 4. Сохраняем (put по существующему ключу перезаписывает)
        films.put(id, film);

        log.info("Обновлён фильм: id={}, name={}", id, film.getName());
        return film;
    }

    @Override
    public Film create(Film film) {
        log.info("POST. Создание записи нового фильма");
        String name = film.getName();

        // Проверка на уникальность
        boolean nameExist = films.values().stream()
                .anyMatch(u -> u.getName().equalsIgnoreCase(name));

        if (nameExist) throw new FilmAlreadyExistException("Фильм с таким названием уже существует: " + name);

        film.setId(nextId++);
        log.info("Добавлен фильм: {}", film.getName());

        films.put(film.getId(), film);
        return film;
    }

    @Override
    public void delete(Long id) {

        if (films.remove(id) == null) {
            throw new FilmNotFoundException("Фильм с id=" + id + " не найден");
        }
        log.info("Удалён фильм с id={}", id);
    }

    @Override
    public List<Film> findAll() {
        log.info("GET. Запрос списка фильмов");
        return new ArrayList<>(films.values());
    }

    @Override
    public Optional<Film> findById(Long filmId) {
        log.info("GET. Запрос фильма с ID: {}", filmId);
        return Optional.ofNullable(films.get(filmId));
    }

    @Override
    public void addLike(long filmId, long userId) {
        Film film = films.get(filmId);
        if (film == null) {
            throw new FilmNotFoundException("Фильм с id=" + filmId + " не найден");
        }
        film.getLikes().add(userId); // Set сам защитит от повторного лайка
    }

    @Override
    public void removeLike(long filmId, long userId) {
        Film film = films.get(filmId);
        if (film == null) {
            throw new FilmNotFoundException("Фильм с id=" + filmId + " не найден");
        }
        film.getLikes().remove(userId);
    }

    @Override
    public List<Film> getPopular(int count) {
        return films.values().stream()
                .sorted(Comparator.comparingInt((Film f) -> f.getLikes().size()).reversed())
                .limit(count)
                .collect(Collectors.toList());
    }
}
