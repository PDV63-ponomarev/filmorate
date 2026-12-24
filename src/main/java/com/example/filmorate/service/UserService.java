package com.example.filmorate.service;

import com.example.filmorate.exception.UserNotFoundException;
import com.example.filmorate.model.FriendshipStatus;
import com.example.filmorate.model.User;
import com.example.filmorate.storage.UserStorage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserService {

    private final UserStorage userStorage;

    public UserService(@Qualifier("userDBStorage") UserStorage userStorage) {
        this.userStorage = userStorage;
    }

    public List<User> findAll() {
        return userStorage.findAll();
    }

    public User create(User user) {
        return userStorage.create(user);
    }

    public User update(User user) {
        // проверяем, что пользователь существует
        getUserOrThrow(user.getId());
        return userStorage.update(user);
    }

    public Optional<User> findById(Long id) {
        getUserOrThrow(id);
        return userStorage.findById(id);
    }

    public void delete(Long id) {
        getUserOrThrow(id);
        userStorage.delete(id);
    }

    public User addFriend(long userId, long friendId) {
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

        userStorage.update(user);
        userStorage.update(friend);

        return user;
    }

    public User removeFriend(long userId, long friendId) {
        User user = getUserOrThrow(userId);
        User friend = getUserOrThrow(friendId);

        user.getFriends().remove(friendId);
        friend.getFriends().remove(userId);

        userStorage.update(user);
        userStorage.update(friend);

        log.info("Пользователь {} и {} больше не друзья", userId, friendId);
        return user;
    }

    public List<User> getFriends(long userId) {
        User user = getUserOrThrow(userId);
        return user.getFriends().keySet().stream()
                .map(userStorage::findById)
                .flatMap(Optional::stream)
                .collect(Collectors.toList());
    }

    public List<User> getCommonFriends(long userId, long otherId) {
        User user = getUserOrThrow(userId);
        User other = getUserOrThrow(otherId);

        Set<Long> common = new HashSet<>(user.getFriends().keySet());
        common.retainAll(other.getFriends().keySet());

        return common.stream()
                .map(userStorage::findById)
                .flatMap(Optional::stream)
                .collect(Collectors.toList());
    }

    private User getUserOrThrow(long id) {
        return userStorage.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с id=" + id + " не найден"));
    }
}
