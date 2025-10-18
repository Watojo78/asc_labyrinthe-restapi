package com.gilles.labyrinthe.labyrinthe.dtos;

import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;

/**
 * Projection for {@link com.gilles.labyrinthe.labyrinthe.entities.Labyrinthe}
 */
public interface LabyrintheInfo {
    String getId();

    Instant getCreatedAt();

    Instant getUpdatedAt();

    String getName();

    int getRows();

    int getCols();


    @Value("#{target.currentSimulation != null }")
    boolean isInSimulation();

}