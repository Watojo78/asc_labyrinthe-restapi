package com.gilles.labyrinthe.simulations.dto;

import com.gilles.labyrinthe.simulations.dto.enums.SimulationMessageType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SimulationEvent {
    private Object value;
    private SimulationMessageType type ;

}
