package com.gilles.labyrinthe.labyrinthe.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LabyrintheRegister {
    @NotBlank(message = "Le nom est obligatoire")
    @NotNull(message = "Le nom est obligatoire")
    private String name;

    @NotBlank(message = "Le nombre de lignes est obligatoire")
    @Min(value = 3, message = "Le nombre de ligne doit etre supérieur à 3")
    private int rows;

    @NotBlank(message = "Le nombre de colonnes est obligatoire")
    @Min(value = 3, message = "Le nombre de ligne doit etre supérieur à 3")
    private int cols;
}
