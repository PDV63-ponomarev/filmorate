package com.example.filmorate.controller;

import com.example.filmorate.model.Film;

import com.example.filmorate.storage.FilmStorage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Slf4j
@RestController
@RequiredArgsConstructor
public class FilmController {
    private final FilmStorage filmStorage;

    @GetMapping("/films")
    public List<Film> findAll(){
        return filmStorage.findAll();
    }

    @PostMapping("/film")
    public Film create(@RequestBody @Valid Film film){
        return filmStorage.create(film);
    }

    @PutMapping("/film/{filmId}")
    public Film update(@RequestBody @Valid Film film){
        return filmStorage.update(film);
    }

    @GetMapping("/film/{filmId}")
    public Optional<Film> findById(@RequestBody @Valid int id){
        return filmStorage.findById(id);
    }

    @DeleteMapping("/film/{filmId}")
    public void deleteFilm(@RequestBody @Valid int filmId){filmStorage.delete(filmId);}

}
