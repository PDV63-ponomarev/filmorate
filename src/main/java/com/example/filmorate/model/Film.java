package com.example.filmorate.model;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Film {

    private Long id;

    @NotBlank
    private String name;

    @NotBlank
    @Size(max = 200)
    private String description;

    @NotNull
    @PastOrPresent
    private LocalDate release_date;

    @Positive
    private int duration;

    @Builder.Default
    // id пользователей, поставивших лайк
    private Set<Long> likes = new HashSet<>();

    private Set<Genre> genres;

    @NotNull
    private Mpa mpa;
}
