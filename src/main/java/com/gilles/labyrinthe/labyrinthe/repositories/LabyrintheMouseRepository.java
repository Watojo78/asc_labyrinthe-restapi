package com.gilles.labyrinthe.labyrinthe.repositories;

import com.gilles.labyrinthe.labyrinthe.entities.Labyrinthe;
import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheMouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LabyrintheMouseRepository extends JpaRepository<LabyrintheMouse, String> {

    boolean existsByLabyrintheAndName(Labyrinthe labyrinthe, String name);

    boolean existsByLabyrintheAndNameAndIdNot(Labyrinthe labyrinthe, String name, String id);

    boolean existsByLabyrintheAndRowAndCol(Labyrinthe labyrinthe, int row, int col);

    boolean existsByLabyrintheAndRowAndColAndIdNot(Labyrinthe labyrinthe, int row, int col, String id);
}
