package com.example.filmorate;

import com.example.filmorate.exception.FilmAlreadyExistException;
import com.example.filmorate.exception.FilmNotFoundException;
import com.example.filmorate.model.Film;
import com.example.filmorate.model.Genre;
import com.example.filmorate.model.Mpa;
import com.example.filmorate.storage.db.FilmDBStorage;
import com.example.filmorate.storage.db.UserDBStorage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@AutoConfigureTestDatabase
@Transactional
class FilmDBStorageTest {

    @Autowired
    private FilmDBStorage filmStorage;

    @Autowired
    private UserDBStorage userStorage;

    private Film newFilm(String suffix) {
        return Film.builder()
                .name("Film " + suffix)
                .description("Description " + suffix)
                .release_date(LocalDate.of(2000, 1, 1))
                .duration(120)
                .mpa(Mpa.builder().id(1L).build())
                .genres(Set.of(Genre.builder().id(1L).build()))
                .build();
    }

    @Test
    void create_shouldAssignIdAndPersist() {
        Film created = filmStorage.create(newFilm("1"));

        assertThat(created.getId()).isNotNull();
        Optional<Film> found = filmStorage.findById(created.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Film 1");
        assertThat(found.get().getMpa()).isNotNull();
        assertThat(found.get().getMpa().getId()).isEqualTo(1L);
        assertThat(found.get().getGenres()).isNotEmpty();
    }

    @Test
    void create_shouldThrow_whenNameExists() {
        filmStorage.create(newFilm("2"));

        assertThatThrownBy(() -> filmStorage.create(newFilm("2")))
                .isInstanceOf(FilmAlreadyExistException.class);
    }

    @Test
    void findById_shouldReturnEmpty_whenNotFound() {
        assertThat(filmStorage.findById(999999L)).isEmpty();
    }

    @Test
    void findAll_shouldReturnAllFilms() {
        int before = filmStorage.findAll().size();
        filmStorage.create(newFilm("3"));
        filmStorage.create(newFilm("4"));

        List<Film> all = filmStorage.findAll();
        assertThat(all).hasSize(before + 2);
    }

    @Test
    void update_shouldChangeFieldsAndGenres() {
        Film created = filmStorage.create(newFilm("5"));
        created.setName("Updated Film 5");
        created.setGenres(Set.of(Genre.builder().id(2L).build()));

        Film updated = filmStorage.update(created);

        assertThat(updated.getName()).isEqualTo("Updated Film 5");
        Optional<Film> found = filmStorage.findById(created.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getGenres())
                .extracting(Genre::getId)
                .containsExactly(2L);
    }

    @Test
    void update_shouldThrow_whenFilmNotFound() {
        Film film = newFilm("6");
        film.setId(999999L);

        assertThatThrownBy(() -> filmStorage.update(film))
                .isInstanceOf(FilmNotFoundException.class);
    }

    @Test
    void delete_shouldRemoveFilm() {
        Film created = filmStorage.create(newFilm("7"));
        Long id = created.getId();

        filmStorage.delete(id);

        assertThat(filmStorage.findById(id)).isEmpty();
    }

    @Test
    void delete_shouldThrow_whenNotFound() {
        assertThatThrownBy(() -> filmStorage.delete(999999L))
                .isInstanceOf(FilmNotFoundException.class);
    }

    @Test
    void addLike_shouldAddLike() {
        Film film = filmStorage.create(newFilm("8"));
        var user = userStorage.create(com.example.filmorate.model.User.builder()
                .email("like8@mail.ru").login("like8").name("Like 8")
                .birthday(LocalDate.of(1990, 1, 1)).build());

        filmStorage.addLike(film.getId(), user.getId());

        Optional<Film> found = filmStorage.findById(film.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getLikes()).contains(user.getId());
    }

    @Test
    void addLike_shouldNotDuplicateLike() {
        Film film = filmStorage.create(newFilm("9"));
        var user = userStorage.create(com.example.filmorate.model.User.builder()
                .email("like9@mail.ru").login("like9").name("Like 9")
                .birthday(LocalDate.of(1990, 1, 1)).build());

        filmStorage.addLike(film.getId(), user.getId());
        filmStorage.addLike(film.getId(), user.getId()); // повторно — не ошибка

        Optional<Film> found = filmStorage.findById(film.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getLikes()).containsOnlyOnce(user.getId());
    }

    @Test
    void removeLike_shouldRemoveLike() {
        Film film = filmStorage.create(newFilm("10"));
        var user = userStorage.create(com.example.filmorate.model.User.builder()
                .email("like10@mail.ru").login("like10").name("Like 10")
                .birthday(LocalDate.of(1990, 1, 1)).build());
        filmStorage.addLike(film.getId(), user.getId());

        filmStorage.removeLike(film.getId(), user.getId());

        Optional<Film> found = filmStorage.findById(film.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getLikes()).doesNotContain(user.getId());
    }

    @Test
    void getPopular_shouldReturnFilmsSortedByLikes() {
        Film f1 = filmStorage.create(newFilm("11"));
        Film f2 = filmStorage.create(newFilm("12"));
        var u1 = userStorage.create(com.example.filmorate.model.User.builder()
                .email("pop1@mail.ru").login("pop1").name("Pop 1")
                .birthday(LocalDate.of(1990, 1, 1)).build());
        var u2 = userStorage.create(com.example.filmorate.model.User.builder()
                .email("pop2@mail.ru").login("pop2").name("Pop 2")
                .birthday(LocalDate.of(1990, 1, 1)).build());

        filmStorage.addLike(f1.getId(), u1.getId());
        filmStorage.addLike(f1.getId(), u2.getId());
        filmStorage.addLike(f2.getId(), u1.getId());

        List<Film> popular = filmStorage.getPopular(10);

        assertThat(popular).isNotEmpty();
        assertThat(popular.get(0).getId()).isEqualTo(f1.getId());
    }
}