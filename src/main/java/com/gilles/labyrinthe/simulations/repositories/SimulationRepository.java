package com.gilles.labyrinthe.simulations.repositories;

import com.gilles.labyrinthe.simulations.dto.SimulationFullInfo;
import com.gilles.labyrinthe.simulations.entities.Simulation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SimulationRepository extends JpaRepository<Simulation, String> {
    Optional<Simulation> findByState(@Param("state") Simulation.State state);
    @Query("from Simulation simulation where simulation.id = :id")
    Optional<SimulationFullInfo> getFullDetails(@Param("id") String id);
}
