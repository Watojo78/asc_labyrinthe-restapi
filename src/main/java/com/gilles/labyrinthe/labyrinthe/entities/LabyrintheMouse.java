package com.gilles.labyrinthe.labyrinthe.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gilles.labyrinthe.commons.entities.Mouse;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "labyrinthe_mouses")
@Getter
@Setter
public class LabyrintheMouse extends Mouse {


    @ManyToOne()
    @JsonIgnore
    private Labyrinthe labyrinthe;

}
