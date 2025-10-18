package com.gilles.labyrinthe.labyrinthe.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gilles.labyrinthe.commons.entities.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "labyrinthe_tiles")
@Getter
@Setter
public class LabyrintheTile extends BaseEntity {

    @Column(name = "pos_row")
    protected int row = 0;
    @Column(name = "pos_col")
    protected int col = 0;

    protected boolean northWall;
    protected boolean southWall;
    protected boolean eastWall;
    protected boolean westWall;

    @ManyToOne()
    @JsonIgnore
    private Labyrinthe labyrinthe;
}
