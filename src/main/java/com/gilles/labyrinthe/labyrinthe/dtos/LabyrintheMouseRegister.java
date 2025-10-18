package com.gilles.labyrinthe.labyrinthe.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LabyrintheMouseRegister {
    @Min(0)
    @NotNull
    private int row;
    @Min(0)
    @NotNull
    private int col;
    @NotBlank
    private String name;
    @NotBlank
    private String color;
    @Positive
    @NotNull
    private int health;
}
