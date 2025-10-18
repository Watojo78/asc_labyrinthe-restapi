package com.gilles.labyrinthe.commons.entities;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MappedSuperclass
public class Mouse extends BaseEntity {
    @Column(name = "pos_row")
    private int row = 0;
    @Column(name = "pos_col")
    private int col = 0;
    private String color;
    private int health = 10;
    private String name;
}
