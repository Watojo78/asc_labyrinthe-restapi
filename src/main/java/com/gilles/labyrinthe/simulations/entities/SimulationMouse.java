package com.gilles.labyrinthe.simulations.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gilles.labyrinthe.commons.entities.Mouse;
import com.gilles.labyrinthe.simulations.engines.RunningSimulationItem;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "simulation_mouses")
public class SimulationMouse extends Mouse implements RunningSimulationItem {


    @ManyToOne()
    @JsonIgnore
    private Simulation simulation;

}
