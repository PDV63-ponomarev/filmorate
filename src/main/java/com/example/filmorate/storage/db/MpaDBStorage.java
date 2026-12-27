package com.example.filmorate.storage.db;

import com.example.filmorate.model.Mpa;
import com.example.filmorate.storage.MpaStorage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MpaDBStorage implements MpaStorage {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Mpa> mpaRowMapper = (rs, rn) -> Mpa.builder()
            .id(rs.getLong("id"))
            .name(rs.getString("name"))
            .build();

    public MpaDBStorage(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Mpa> findAll() {
        return jdbcTemplate.query("SELECT * FROM Mpa ORDER BY id", mpaRowMapper);
    }

    @Override
    public Optional<Mpa> findById(Long id) {
        List<Mpa> mpas = jdbcTemplate.query(
                "SELECT * FROM Mpa WHERE id = ?", mpaRowMapper, id);
        return mpas.isEmpty() ? Optional.empty() : Optional.of(mpas.get(0));
    }
}