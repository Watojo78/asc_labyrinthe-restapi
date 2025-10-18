package com.gilles.labyrinthe.labyrinthe.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gilles.labyrinthe.commons.entities.Item;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "labyrinthe_resources")
public class LabyrintheResource extends Item {


    @ManyToOne()
    @JsonIgnore
    private Labyrinthe labyrinthe;
}
