package com.gilles.labyrinthe.simulations.engines;

public enum SimulationMove {
    NORTH(-1, 0),
    SOUTH(1, 0),
    EAST(0, 1),
    WEST(0, -1);

    public int row;
    public int col;

    SimulationMove(int row, int col){
        this.row = row;
        this.col = col;
    }

}
