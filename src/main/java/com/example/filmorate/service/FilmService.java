package com.example.filmorate.service;

import com.example.filmorate.exception.FilmAlreadyExistException;
import com.example.filmorate.exception.UserNotFoundException;
import com.example.filmorate.model.Film;
import com.example.filmorate.storage.FilmStorage;
import com.example.filmorate.storage.UserStorage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FilmService {

    private static final int POPULAR_LIMIT = 10;

    private final FilmStorage filmStorage;
    private final UserStorage userStorage;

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
        Film film = getFilmOrThrow(filmId);
        film.getLikes().remove(userId);
        filmStorage.update(film);

        log.info("Пользователь {} убрал лайк с фильма {}", userId, filmId);
        return film;
    }

    public List<Film> getPopular(int count) {
        int limit = (count <= 0) ? POPULAR_LIMIT : count;
        return filmStorage.findAll().stream()
                .sorted(Comparator.comparingInt((Film f) -> f.getLikes().size()).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    private Film getFilmOrThrow(long id) {
        return filmStorage.findById(id)
                .orElseThrow(() -> new FilmAlreadyExistException("Фильм с id=" + id + " не найден"));
    }
}