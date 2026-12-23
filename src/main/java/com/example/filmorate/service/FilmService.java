package com.example.filmorate.service;

import com.example.filmorate.exception.FilmNotFoundException;
import com.example.filmorate.exception.UserNotFoundException;
import com.example.filmorate.model.Film;
import com.example.filmorate.storage.FilmStorage;
import com.example.filmorate.storage.UserStorage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FilmService {

    private final FilmStorage filmStorage;
    private final UserStorage userStorage;

    public FilmService(@Qualifier("filmDBStorage") FilmStorage filmStorage,
                       @Qualifier("userDBStorage") UserStorage userStorage) {
        this.filmStorage = filmStorage;
        this.userStorage = userStorage;
    }

    public List<Film> findAll() {
        return filmStorage.findAll();
    }

    public void delete(Long filmId) {
        getFilmOrThrow(filmId);
        filmStorage.delete(filmId);
    }

    public Film create(Film film){
        return filmStorage.create(film);
    }

    public Film update(Film film){
        getFilmOrThrow(film.getId());
        return filmStorage.update(film);
    }

    public Optional<Film> findById(Long filmId) {
        getFilmOrThrow(filmId);
        return  filmStorage.findById(filmId);
    }


    public Film addLike(long filmId, long userId) {
        Film film = getFilmOrThrow(filmId);
        // проверяем, что пользователь существует
        userStorage.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с id=" + userId + " не найден"));

        // Set сам защитит от повторного лайка
        film.getLikes().add(userId);
        filmStorage.update(film);

        log.info("Пользователь {} поставил лайк фильму {}", userId, filmId);
        return film;
    }

    public Film removeLike(long filmId, long userId) {
        userStorage.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с id=" + userId + " не найден"));

        Film film = getFilmOrThrow(filmId);
        film.getLikes().remove(userId);
        filmStorage.update(film);

        log.info("Пользователь {} убрал лайк с фильма {}", userId, filmId);
        return film;
    }

    public List<Film> getPopular(int count) {
        return filmStorage.findAll().stream()
                .sorted(Comparator.comparingInt((Film f) -> f.getLikes().size()).reversed())
                .limit(count)
                .collect(Collectors.toList());
    }


    private Film getFilmOrThrow(long id) {
        return filmStorage.findById(id)
                .orElseThrow(() -> new FilmNotFoundException("Фильм с id=" + id + " не найден"));
    }
}