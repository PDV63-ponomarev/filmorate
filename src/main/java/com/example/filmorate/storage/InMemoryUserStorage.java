package com.example.filmorate.storage;

import com.example.filmorate.exception.UserAlreadyExistException;
import com.example.filmorate.exception.UserNotFoundException;
import com.example.filmorate.model.FriendshipStatus;
import com.example.filmorate.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class InMemoryUserStorage implements UserStorage{
    private final Map<Long, User> users = new HashMap<>();
    private long nextId = 1;

    @Override
    public List<User> findAll() {
        log.info("GET. Запрос списка пользователей");
        return new ArrayList<>(users.values());
    }

    @Override
    public User create(User user) {
        log.info("POST. Создание записи нового пользователя");
        String email = user.getEmail();
        String login = user.getLogin();

        boolean emailExists = users.values().stream()
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
        boolean loginExists = users.values().stream()
                .anyMatch(u -> u.getLogin().equals(login));

        if (emailExists) throw new UserAlreadyExistException("email " + email + " уже существует");
        if (loginExists) throw new UserAlreadyExistException("login " + login + " уже существует");

        if (user.getName() == null || user.getName().isBlank()){
            user.setName(login);
        }

        user.setId(nextId++);
        log.info("Добавлен пользователь: {} c ID: {}", user.getName(), user.getId());

        users.put(user.getId(), user);
        return user;
    }

    @Override
    public User update(User user) {
        log.info("PUT. Редактирование пользователя c ID: {}", user.getId());

        if (user.getId() == null) { // если id в модели типа Integer (рекомендуется)
            throw new UserNotFoundException("Id должен быть указан");
        }
        long id = user.getId();

        User existing = users.get(id);
        if (existing == null) {
            throw new UserNotFoundException("Пользователь не найден: id=" + id);
        }

        boolean emailTaken = users.values().stream()
                .filter(u -> u.getId() != id)   // исключаем самого себя
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(user.getEmail()));
        if (emailTaken) {
            throw new UserAlreadyExistException("Email уже занят: " + user.getEmail());
        }

        boolean loginTaken = users.values().stream()
                .filter(u -> u.getId() != id)  // исключаем самого себя
                .anyMatch(u -> u.getLogin().equals(user.getLogin()));
        if (loginTaken) {
            throw new UserAlreadyExistException("Логин уже занят: " + user.getLogin());
        }

        if (user.getName() == null || user.getName().isBlank()) {
            user.setName(user.getLogin());
        }

        users.put(id, user);

        log.info("Обновлён пользователь: id={}, login={}", id, user.getLogin());
        return user;
    }

    @Override
    public void delete(Long id) {
        if (users.remove(id) == null) {
            throw new UserNotFoundException("Пользователь с id=" + id + " не найден");
        }
        log.info("Удалён пользователь с id={}", id);
    }

    @Override
    public Optional<User> findById(Long id) {
        log.info("GET. Запрос пользователя с ID: {}", id);
        return Optional.ofNullable(users.get(id));
    }
    @Override
    public void addFriend(long userId, long friendId) {
        User user = getUserOrThrow(userId);
        User friend = getUserOrThrow(friendId);

        // был ли встречный запрос от friend к user
        boolean counterRequest = friend.getFriends().containsKey(userId);

        if (counterRequest) {
            // второй пользователь согласился -> дружба подтверждается у обоих
            user.getFriends().put(friendId, FriendshipStatus.CONFIRMED);
            friend.getFriends().put(userId, FriendshipStatus.CONFIRMED);
            log.info("Дружба между {} и {} подтверждена", userId, friendId);
        } else {
            // обычная заявка, ждём подтверждения
            user.getFriends().put(friendId, FriendshipStatus.UNCONFIRMED);
            log.info("Пользователь {} отправил заявку в друзья пользователю {}", userId, friendId);
        }
    }

    @Override
    public void removeFriend(long userId, long friendId) {
        User user = getUserOrThrow(userId);
        User friend = getUserOrThrow(friendId);

        user.getFriends().remove(friendId);
        friend.getFriends().remove(userId);

        log.info("Пользователь {} и {} больше не друзья", userId, friendId);
    }

    @Override
    public List<User> getFriends(long userId) {
        User user = getUserOrThrow(userId);
        return user.getFriends().keySet().stream()
                .map(users::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> getCommonFriends(long userId, long otherId) {
        User user = getUserOrThrow(userId);
        User other = getUserOrThrow(otherId);

        Set<Long> common = new HashSet<>(user.getFriends().keySet());
        common.retainAll(other.getFriends().keySet());

        return common.stream()
                .map(users::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private User getUserOrThrow(long id) {
        User user = users.get(id);
        if (user == null) {
            throw new UserNotFoundException("Пользователь с id=" + id + " не найден");
        }
        return user;
    }
}
