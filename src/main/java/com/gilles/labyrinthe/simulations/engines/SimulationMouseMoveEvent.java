package com.gilles.labyrinthe.simulations.engines;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class SimulationMouseMoveEvent {
    String mouse;
    int row;
    int col;
    SimulationMove move;
}
