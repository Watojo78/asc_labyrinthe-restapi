package com.gilles.labyrinthe.labyrinthe.dtos;

import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheMouse;
import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheResource;
import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheTile;
import com.gilles.labyrinthe.simulations.entities.Simulation;

import java.time.Instant;
import java.util.List;

/**
 * Projection for {@link com.gilles.labyrinthe.labyrinthe.entities.Labyrinthe}
 */
public interface LabyrintheFullInfo {
    String getId();

    Instant getCreatedAt();

    Instant getUpdatedAt();

    String getName();

    int getRows();

    int getCols();

    SimulationInfo getCurrentSimulation();

    List<LabyrintheTile> getTiles();

    List<LabyrintheMouse> getMouses();

    List<LabyrintheResource> getResources();

    /**
     * Projection for {@link com.gilles.labyrinthe.simulations.entities.Simulation}
     */
    interface SimulationInfo {
        String getId();

        Instant getCreatedAt();

        Instant getUpdatedAt();

        String getName();

        int getRows();

        int getCols();

        Simulation.State getState();
    }
}