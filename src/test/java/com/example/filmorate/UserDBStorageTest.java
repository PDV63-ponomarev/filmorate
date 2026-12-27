package com.example.filmorate;


import com.example.filmorate.exception.UserAlreadyExistException;
import com.example.filmorate.exception.UserNotFoundException;
import com.example.filmorate.model.User;
import com.example.filmorate.storage.db.UserDBStorage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@AutoConfigureTestDatabase
@Transactional
class UserDBStorageTest {

    @Autowired
    private UserDBStorage userStorage;

    private User newUser(String suffix) {
        return User.builder()
                .email("user" + suffix + "@mail.ru")
                .login("login" + suffix)
                .name("Name " + suffix)
                .birthday(LocalDate.of(1990, 1, 1))
                .build();
    }

    @Test
    void create_shouldAssignIdAndPersist() {
        User created = userStorage.create(newUser("1"));

        assertThat(created.getId()).isNotNull();
        Optional<User> found = userStorage.findById(created.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("user1@mail.ru");
        assertThat(found.get().getLogin()).isEqualTo("login1");
    }

    @Test
    void create_shouldThrow_whenEmailOrLoginExists() {
        userStorage.create(newUser("2"));

        assertThatThrownBy(() -> userStorage.create(newUser("2")))
                .isInstanceOf(UserAlreadyExistException.class);
    }

    @Test
    void findById_shouldReturnEmpty_whenNotFound() {
        assertThat(userStorage.findById(999999L)).isEmpty();
    }

    @Test
    void findAll_shouldReturnAllUsers() {
        int before = userStorage.findAll().size();
        userStorage.create(newUser("3"));
        userStorage.create(newUser("4"));

        List<User> all = userStorage.findAll();
        assertThat(all).hasSize(before + 2);
    }

    @Test
    void update_shouldChangeFields() {
        User created = userStorage.create(newUser("5"));
        created.setName("Updated Name");
        created.setEmail("updated5@mail.ru");

        User updated = userStorage.update(created);

        assertThat(updated.getName()).isEqualTo("Updated Name");
        Optional<User> found = userStorage.findById(created.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("updated5@mail.ru");
    }

    @Test
    void update_shouldThrow_whenUserNotFound() {
        User user = newUser("6");
        user.setId(999999L);

        assertThatThrownBy(() -> userStorage.update(user))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void delete_shouldRemoveUser() {
        User created = userStorage.create(newUser("7"));
        Long id = created.getId();

        userStorage.delete(id);

        assertThat(userStorage.findById(id)).isEmpty();
    }

    @Test
    void delete_shouldThrow_whenNotFound() {
        assertThatThrownBy(() -> userStorage.delete(999999L))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void addFriend_shouldCreateUnconfirmedRequest() {
        User u1 = userStorage.create(newUser("8"));
        User u2 = userStorage.create(newUser("9"));

        userStorage.addFriend(u1.getId(), u2.getId());

        List<User> friends = userStorage.getFriends(u1.getId());
        assertThat(friends).extracting(User::getId).contains(u2.getId());
    }

    @Test
    void addFriend_shouldConfirm_whenCounterRequestExists() {
        User u1 = userStorage.create(newUser("10"));
        User u2 = userStorage.create(newUser("11"));

        userStorage.addFriend(u1.getId(), u2.getId()); // заявка u1 -> u2
        userStorage.addFriend(u2.getId(), u1.getId()); // встречная -> подтверждение

        assertThat(userStorage.getFriends(u1.getId()))
                .extracting(User::getId).contains(u2.getId());
        assertThat(userStorage.getFriends(u2.getId()))
                .extracting(User::getId).contains(u1.getId());
    }

    @Test
    void removeFriend_shouldRemoveBothDirections() {
        User u1 = userStorage.create(newUser("12"));
        User u2 = userStorage.create(newUser("13"));
        userStorage.addFriend(u1.getId(), u2.getId());
        userStorage.addFriend(u2.getId(), u1.getId());

        userStorage.removeFriend(u1.getId(), u2.getId());

        assertThat(userStorage.getFriends(u1.getId())).isEmpty();
        assertThat(userStorage.getFriends(u2.getId())).isEmpty();
    }

    @Test
    void getCommonFriends_shouldReturnIntersection() {
        User u1 = userStorage.create(newUser("14"));
        User u2 = userStorage.create(newUser("15"));
        User common = userStorage.create(newUser("16"));

        userStorage.addFriend(u1.getId(), common.getId());
        userStorage.addFriend(common.getId(), u1.getId());
        userStorage.addFriend(u2.getId(), common.getId());
        userStorage.addFriend(common.getId(), u2.getId());

        List<User> commonFriends = userStorage.getCommonFriends(u1.getId(), u2.getId());
        assertThat(commonFriends).extracting(User::getId).contains(common.getId());
    }
}