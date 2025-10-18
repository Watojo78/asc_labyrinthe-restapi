package com.gilles.labyrinthe.labyrinthe.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gilles.labyrinthe.commons.entities.BaseEntity;
import com.gilles.labyrinthe.simulations.entities.Simulation;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;


@Getter
@Setter
@Entity
@Table(name = "labyrinthes")
public class Labyrinthe extends BaseEntity {
    @Column(unique = true, nullable = false)
    private String name;

    @Column(name = "row_count")
    private int rows;
    @Column(name = "col_count")
    private int cols;


    @OneToMany(mappedBy = "labyrinthe", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<LabyrintheTile> tiles;

    @OneToMany(mappedBy = "labyrinthe", cascade = CascadeType.ALL)
    private List<LabyrintheMouse> mouses;

    @OneToMany(mappedBy = "labyrinthe", cascade = CascadeType.ALL)
    private List<LabyrintheResource> resources;


    @OneToOne
    private Simulation currentSimulation;

    @JsonIgnore
    public boolean isInSimulation() {
        return currentSimulation != null;
    }


}