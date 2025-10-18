package com.gilles.labyrinthe.labyrinthe.repositories;


import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheTile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface LabyrintheTileRepository extends JpaRepository<LabyrintheTile, String> {
}
