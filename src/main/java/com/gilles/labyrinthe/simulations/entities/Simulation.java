package com.gilles.labyrinthe.simulations.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gilles.labyrinthe.commons.entities.BaseEntity;
import com.gilles.labyrinthe.labyrinthe.entities.Labyrinthe;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Entity
@Table(name = "simulations")
@Getter
@Setter
public class Simulation extends BaseEntity {
    private String name;
    @Column(name = "rows_count")
    private int rows;
    @Column(name = "cols_count")
    private int cols;

    @Enumerated(EnumType.STRING)
    private State state = State.WAITING;

    @ManyToOne(fetch = FetchType.EAGER)
    @JsonIgnore
    @JoinColumn(name = "labyrinthe_id", nullable = false)
    private Labyrinthe labyrinthe;

    @OneToMany(mappedBy = "simulation", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Set<SimulationMouse> mouses;

    @OneToMany(mappedBy = "simulation", cascade = CascadeType.ALL,  fetch = FetchType.EAGER)
    private Set<SimulationResource> resources;


    @Getter
    @AllArgsConstructor
    public enum State {
        RUNNING("RUNNING"),
        WAITING("WAITING"),
        READY("READY"),
        STOPPED("STOPPED"),
        FINISHED("FINISHED");

        private final String value;

        public static State fromValue(String value) {
            for (State state : State.values()) {
                if (state.getValue().equals(value)) {
                    return state;
                }
            }
            return null;
        }

        @Override
        public String toString() {
            return value;
        }

    }
}
