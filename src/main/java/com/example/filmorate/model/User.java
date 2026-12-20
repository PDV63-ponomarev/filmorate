package com.example.filmorate.model;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Long id;

    @Email(regexp = ".+@.+\\..+", message = "Email должен содержать @ и домен с точкой")
    @NotBlank
    private String email;

    @NotBlank
    @Pattern(regexp = "\\S+", message = "login не должен содержать пробелов")
    private String login;

    private String name;

    @Past
    private LocalDate birthday;

    @Builder.Default
    private Map<Long, FriendshipStatus> friends = new HashMap<>();
}

