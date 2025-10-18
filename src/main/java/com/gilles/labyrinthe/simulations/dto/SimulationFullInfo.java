package com.gilles.labyrinthe.simulations.dto;

import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheTile;
import com.gilles.labyrinthe.simulations.entities.Simulation;
import com.gilles.labyrinthe.simulations.entities.SimulationMouse;
import com.gilles.labyrinthe.simulations.entities.SimulationResource;

import java.time.Instant;
import java.util.List;
import java.util.Set;

/**
 * Projection for {@link com.gilles.labyrinthe.simulations.entities.Simulation}
 */
public interface SimulationFullInfo {
    String getId();

    Instant getCreatedAt();

    Instant getUpdatedAt();

    String getName();

    int getRows();

    int getCols();

    Simulation.State getState();

    LabyrintheInfo getLabyrinthe();

    Set<SimulationMouse> getMouses();

    Set<SimulationResource> getResources();

    /**
     * Projection for {@link com.gilles.labyrinthe.labyrinthe.entities.Labyrinthe}
     */
    interface LabyrintheInfo {
        String getId();

        Instant getCreatedAt();

        Instant getUpdatedAt();

        String getName();

        int getRows();

        int getCols();

        List<LabyrintheTile> getTiles();

    }
}