package com.example.filmorate.storage.db;

import com.example.filmorate.exception.UserAlreadyExistException;
import com.example.filmorate.exception.UserNotFoundException;
import com.example.filmorate.model.FriendshipStatus;
import com.example.filmorate.model.User;
import com.example.filmorate.storage.UserStorage;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.*;

import org.slf4j.Logger;

@Component
public class UserDBStorage implements UserStorage {
    private final Logger log = LoggerFactory.getLogger(UserDBStorage.class);

    private final JdbcTemplate jdbcTemplate;

    public UserDBStorage(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate=jdbcTemplate;
    }

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> User.builder()
            .id(rs.getLong("id"))
            .email(rs.getString("email"))
            .login(rs.getString("login"))
            .name(rs.getString("name"))
            .birthday(rs.getObject("birthday", LocalDate.class))
            .build();


    @Override
    public List<User> findAll() {
        log.info("Запрос списка пользователей");
        List<User> users = jdbcTemplate.query("SELECT * FROM users", userRowMapper);
        users.forEach(this::fillFriends);
        log.info("Найдено пользователей: {}", users.size());
        return users;
    }

    @Override
    public User create(User user) {

        log.info("Создание нового пользователя");
        if (user.getName() == null || user.getName().isBlank()) {
            user.setName(user.getLogin());
        }

        String insertSql = "INSERT INTO users (email, login, name, birthday) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        try {
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, user.getEmail());
                ps.setString(2, user.getLogin());
                ps.setString(3, user.getName());
                ps.setObject(4, user.getBirthday());
                return ps;
            }, keyHolder);

            Number key = keyHolder.getKey();
            if (key != null) {
                user.setId(key.longValue());
            }
            log.info("Добавлен пользователь: {} c ID: {}", user.getName(), user.getId());
            return user;
        } catch (DuplicateKeyException e) {
            log.error("DuplicateKeyException: {}", e.getMessage());
            throw new UserAlreadyExistException("email или login уже существует");
        }
    }

    @Override
    public User update(User user) {
        log.info("Редактирование пользователя с id={}", user.getId());
        if (user.getId() == null) {
            throw new UserNotFoundException("Id должен быть указан");
        }
        long id = user.getId();

        if (user.getName() == null || user.getName().isBlank()) {
            user.setName(user.getLogin());
        }

        String updateSql = "UPDATE users SET email = ?, login = ?, name = ?, birthday = ? WHERE id = ?";
        int updated;
        try {
            updated = jdbcTemplate.update(updateSql,
                    user.getEmail(),
                    user.getLogin(),
                    user.getName(),
                    user.getBirthday(),
                    id);
        } catch (DuplicateKeyException e) {
            throw new UserAlreadyExistException("Email или login уже занят: " + user.getEmail() + " / " + user.getLogin());
        }

        if (updated == 0) {
            throw new UserNotFoundException("Пользователь не найден: id=" + id);
        }

        log.info("Обновлён пользователь: id={}, login={}", id, user.getLogin());
        return user;
    }

    @Override
    public void delete(Long id) {
        log.info("Удаление пользователя с id={}", id);

        int deleted = jdbcTemplate.update("DELETE FROM users WHERE id = ?", id);

        if (deleted == 0) {
            throw new UserNotFoundException("Пользователь с id=" + id + " не найден");
        }

        log.info("Удалён пользователь с id={}", id);
    }

    @Override
    public Optional<User> findById(Long id) {
        log.info("Запрос пользователя с id={}", id);
        List<User> users = jdbcTemplate.query("SELECT * FROM users WHERE id = ?", userRowMapper, id);
        if (users.isEmpty()) {
            log.info("Пользователь с id={} не найден", id);
            return Optional.empty();
        }
        log.info("Найден пользователь: id={}, name={}", users.get(0).getId(), users.get(0).getName());
        User user = users.get(0);
        fillFriends(user);
        return Optional.of(user);
    }

    @Override
    public void addFriend(long userId, long friendId) {
        // Проверяем, есть ли встречная заявка от friendId к userId
        String checkSql = "SELECT status FROM Friendship WHERE user_id = ? AND friend_id = ?";
        List<String> counterStatus = jdbcTemplate.query(
                checkSql,
                (rs, rn) -> rs.getString("status"),
                friendId, userId);

        if (!counterStatus.isEmpty()) {
            // Встречная заявка есть -> подтверждаем дружбу у обоих
            jdbcTemplate.update(
                    "MERGE INTO Friendship (user_id, friend_id, status)" +
                            " KEY (user_id, friend_id) VALUES (?, ?, 'CONFIRMED')",
                    userId, friendId);
            jdbcTemplate.update(
                    "MERGE INTO Friendship (user_id, friend_id, status)" +
                            " KEY (user_id, friend_id) VALUES (?, ?, 'CONFIRMED')",
                    friendId, userId);
            log.info("Дружба между {} и {} подтверждена", userId, friendId);
        } else {
            // Обычная заявка
            jdbcTemplate.update(
                    "INSERT INTO Friendship (user_id, friend_id, status) VALUES (?, ?, 'UNCONFIRMED')",
                    userId, friendId);
            log.info("Пользователь {} отправил заявку в друзья пользователю {}", userId, friendId);
        }
    }

    @Override
    public void removeFriend(long userId, long friendId) {
        // Удаляем обе направленные записи
        jdbcTemplate.update(
                "DELETE FROM Friendship WHERE (user_id = ? AND friend_id = ?) OR (user_id = ? AND friend_id = ?)",
                userId, friendId, friendId, userId);
        log.info("Пользователь {} и {} больше не друзья", userId, friendId);
    }

    @Override
    public List<User> getFriends(long userId) {
        String sql = "SELECT u.* FROM Users u " +
                "JOIN Friendship f ON f.friend_id = u.id " +
                "WHERE f.user_id = ?";
        return jdbcTemplate.query(sql, userRowMapper, userId);
    }

    @Override
    public List<User> getCommonFriends(long userId, long otherId) {
        String sql = "SELECT u.* FROM Users u " +
                "JOIN Friendship f1 ON f1.friend_id = u.id AND f1.user_id = ? " +
                "JOIN Friendship f2 ON f2.friend_id = u.id AND f2.user_id = ?";
        return jdbcTemplate.query(sql, userRowMapper, userId, otherId);
    }

    private void fillFriends(User user) {
        String sql = "SELECT friend_id, status FROM Friendship WHERE user_id = ?";
        Map<Long, FriendshipStatus> friends = new HashMap<>();
        jdbcTemplate.query(sql, rs -> {
            friends.put(
                    rs.getLong("friend_id"),
                    FriendshipStatus.valueOf(rs.getString("status"))
            );
        }, user.getId());
        user.setFriends(friends);
    }
}