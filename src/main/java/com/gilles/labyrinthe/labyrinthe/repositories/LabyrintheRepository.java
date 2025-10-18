package com.gilles.labyrinthe.labyrinthe.repositories;


import com.gilles.labyrinthe.labyrinthe.dtos.LabyrintheFullInfo;
import com.gilles.labyrinthe.labyrinthe.dtos.LabyrintheInfo;
import com.gilles.labyrinthe.labyrinthe.entities.Labyrinthe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface LabyrintheRepository extends JpaRepository<Labyrinthe, String> {

    boolean existsByName(String name);


    @Query("from Labyrinthe")
    Page<LabyrintheInfo> getSoft(Pageable pageable);


    @Query("from Labyrinthe labyrinthe where labyrinthe.id = :id")
    Optional<LabyrintheFullInfo> getFullDetails(@Param("id") String id);
}
