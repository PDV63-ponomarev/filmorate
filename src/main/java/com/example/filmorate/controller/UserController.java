package com.example.filmorate.controller;

import com.example.filmorate.model.User;
import com.example.filmorate.service.UserService;
import com.example.filmorate.storage.UserStorage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Slf4j
@RestController
@RequiredArgsConstructor
public class UserController {
    private final UserStorage userStorage;
    private final UserService userService;

    @GetMapping("/users")
    public List<User> findAll(){
        return userStorage.findAll();
    }

    @PostMapping("/user")
    public User create(@RequestBody @Valid User user){
       return userStorage.create(user);
    }

    @PutMapping("/user/{userId}")
    public User update(@RequestBody @Valid User user){
        return userStorage.update(user);
    }

    @GetMapping("/user/{userId}")
    public Optional<User> findById(@RequestBody @Valid int id){
        return userStorage.findById(id);
    }

    @DeleteMapping("/user/{userId}")
    public void deleteFilm(@RequestBody @Valid int id){
        userStorage.delete(id);
    }

    @PutMapping("/{id}/friends/{friendId}")     // добавить в друзья
    public User addFriend(@PathVariable Long id, @PathVariable Long friendId) {
        return userService.addFriend(id, friendId);
    }

    @DeleteMapping("/{id}/friends/{friendId}")  // удалить из друзей
    public User removeFriend(@PathVariable Long id, @PathVariable Long friendId) {
        return userService.removeFriend(id, friendId);
    }

    @GetMapping("/{id}/friends")                // список друзей
    public List<User> getFriends(@PathVariable Long id) {
        return userService.getFriends(id);
    }

    @GetMapping("/{id}/friends/common/{otherId}") // общие друзья
    public List<User> getCommonFriends(@PathVariable Long id, @PathVariable Long otherId) {
        return userService.getCommonFriends(id, otherId);
    }

}
