package com.gilles.labyrinthe.labyrinthe.repositories;

import com.gilles.labyrinthe.labyrinthe.entities.Labyrinthe;
import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LabyrintheResourceRepository extends JpaRepository<LabyrintheResource, String> {

    boolean existsByLabyrintheAndRowAndColAndIdNot(Labyrinthe labyrinthe, int row, int col, String id);

    boolean existsByLabyrintheAndRowAndCol(Labyrinthe labyrinthe, int row, int col);
}