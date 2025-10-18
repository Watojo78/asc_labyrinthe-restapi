package com.gilles.labyrinthe.labyrinthe.dtos;

import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheResource;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LabyrintheResourceRegister {
    @Min(0)
    @NotNull(message = "La position est obligatoire")
    private int row;

    @Min(0)
    @NotNull(message = "La position est obligatoire")
    private int col;

    @NotNull(message = "Le type de ressource est obligatoire")
    private LabyrintheResource.ResourceType type;
}
