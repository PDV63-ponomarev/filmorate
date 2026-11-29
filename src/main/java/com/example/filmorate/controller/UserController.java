package com.example.filmorate.controller;

import com.example.filmorate.model.User;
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

}
