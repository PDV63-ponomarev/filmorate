package com.example.filmorate.controller;

import com.example.filmorate.model.Film;

import com.example.filmorate.service.FilmService;
import com.example.filmorate.storage.FilmStorage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/films")
public class FilmController {
    private final FilmService filmService;

    @GetMapping
    public List<Film> findAll(){
        return filmService.findAll();
    }

    @PostMapping
    public Film create(@RequestBody @Valid Film film){
        return filmService.create(film);
    }

    @PutMapping
    public Film update(@RequestBody @Valid Film film){
        return filmService.update(film);
    }

    @GetMapping("/{filmId}")
    public Optional<Film> findById(@PathVariable @Valid Long filmId){
        return filmService.findById(filmId);
    }

    @DeleteMapping("/{filmId}")
    public void deleteFilm(@PathVariable @Valid Long filmId) {
        filmService.delete(filmId);
    }

    @PutMapping("/{filmId}/like/{userId}")     // поставить лайк
    public Film addLike(@PathVariable Long filmId, @PathVariable Long userId) {
        return filmService.addLike(filmId, userId);
    }

    @DeleteMapping("/{filmId}/like/{userId}")  // убрать лайк
    public Film removeLike(@PathVariable Long filmId, @PathVariable Long userId) {
        return filmService.removeLike(filmId, userId);
    }

    @GetMapping("/popular")                // популярные (опц. ?count=)
    public List<Film> getPopular(@RequestParam(defaultValue = "10") int count) {
        return filmService.getPopular(count);
    }

}
