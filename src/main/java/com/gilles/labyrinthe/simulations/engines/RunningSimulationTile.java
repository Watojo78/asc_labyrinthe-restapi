package com.gilles.labyrinthe.simulations.engines;

import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheTile;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RunningSimulationTile  {

    protected int row = 0;
    protected int col = 0;

    protected boolean northWall;
    protected boolean southWall;
    protected boolean eastWall;
    protected boolean westWall;


    RunningSimulationItem item;

    public boolean isOpenAt(RunningSimulationMove move) {
        return switch (move.getMove()) {
            case EAST -> !eastWall;
            case WEST -> !westWall;
            case NORTH -> !northWall;
            case SOUTH -> !southWall;
        };
    }
}
