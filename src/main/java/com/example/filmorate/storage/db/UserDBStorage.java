package com.example.filmorate.storage.db;

import com.example.filmorate.model.User;
import com.example.filmorate.storage.UserStorage;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;

@Component
public class UserDBStorage implements UserStorage {
    private final Logger log = LoggerFactory.getLogger(UserDBStorage.class);

    private final JdbcTemplate jdbcTemplate;

    public UserDBStorage(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate=jdbcTemplate;
    }

    @Override
    public List<User> findAll() {
        return List.of();
    }

    @Override
    public User create(User user) {
        return null;
    }

    @Override
    public User update(User user) {
        return null;
    }

    @Override
    public void delete(Long id) {

    }

    @Override
    public Optional<User> findById(Long id) {

        String sql = "select * from USERS where id = ?";

        SqlRowSet userRows = jdbcTemplate.queryForRowSet(sql, id);

        if(userRows.next()){
            User user = User.builder()
                    .id(userRows.getLong("id"))
                    .email(userRows.getString("email"))
                    .login(userRows.getString("login"))
                    .name(userRows.getString("name"))
                    .birthday(userRows.getObject("birthday", LocalDate.class))
                    .build();

            log.info("Найден пользователь: {} {}",
                    user.getId(),
                    user.getName());

            return Optional.of(user);
        }
        else {
            log.info("Пользователь с идентификатором {} не найден", id);
            return Optional.empty();
        }
    }
}
