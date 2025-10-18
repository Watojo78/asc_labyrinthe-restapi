package com.gilles.labyrinthe.simulations.dto;

import com.gilles.labyrinthe.simulations.engines.RunningSimulationTile;
import com.gilles.labyrinthe.simulations.entities.SimulationMouse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor

public class SimulationMouseState {
    private List<RunningSimulationTile> around;
    private SimulationMouse mouse;
    private int aroundCount;
}
