package com.gilles.labyrinthe.simulations.engines;

import com.gilles.labyrinthe.simulations.entities.SimulationMouse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RunningSimulationMove {
    SimulationMouse simulationMouse;
    SimulationMove move;
}
