package com.gilles.labyrinthe.commons.dtos;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public final class RegisterForSimulation {
    private  String labyrinthe;
    private String mouse;


    public boolean isValid() {
        return Objects.nonNull(labyrinthe) && Objects.nonNull(mouse);
    }


}
