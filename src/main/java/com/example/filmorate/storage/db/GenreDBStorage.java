package com.example.filmorate.storage.db;

import com.example.filmorate.model.Genre;
import com.example.filmorate.storage.GenreStorage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class GenreDBStorage implements GenreStorage {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Genre> genreRowMapper = (rs, rn) -> Genre.builder()
            .id(rs.getLong("id"))
            .name(rs.getString("name"))
            .build();

    public GenreDBStorage(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Genre> findAll() {
        return jdbcTemplate.query("SELECT * FROM Genre ORDER BY id", genreRowMapper);
    }

    @Override
    public Optional<Genre> findById(Long id) {
        List<Genre> genres = jdbcTemplate.query(
                "SELECT * FROM Genre WHERE id = ?", genreRowMapper, id);
        return genres.isEmpty() ? Optional.empty() : Optional.of(genres.get(0));
    }
}