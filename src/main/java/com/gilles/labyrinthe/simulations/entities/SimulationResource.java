package com.gilles.labyrinthe.simulations.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gilles.labyrinthe.commons.entities.Item;
import com.gilles.labyrinthe.simulations.engines.RunningSimulationItem;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "simulation_resources")
public class SimulationResource extends Item implements RunningSimulationItem {

    @ManyToOne
    @JsonIgnore
    private Simulation simulation;
}
