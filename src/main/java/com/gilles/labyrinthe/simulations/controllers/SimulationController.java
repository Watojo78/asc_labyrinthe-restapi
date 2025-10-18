package com.gilles.labyrinthe.simulations.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gilles.labyrinthe.simulations.dto.SimulationFullInfo;
import com.gilles.labyrinthe.simulations.services.SimulationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/simulation")
@Tag(name = "Simulation", description = "Simulation API")
@RequiredArgsConstructor
public class SimulationController {
    private final SimulationService simulationService;


    @GetMapping("/{id}")
    @Operation(
            summary = "Récupérer une simulation par son ID",
            description = "Cette opération permet de récupérer une simulation en utilisant son identifiant unique."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Simulation trouvée"),
    })
    public SimulationFullInfo getSimulation(@PathVariable String id) {
        return simulationService.getSimulationFullDetailByIdOrThrow(id);
    }

    @PostMapping("/start")
    @Operation(
            summary = "Démarrer une simulation",
            description = "Démarrer une simulation en état en attente"
    )
    public void startSimulation() {
        simulationService.startSimulation();
    }



    @PostMapping("/{simulationId}/subscribe")
    public void subscribeToSimulationStart(@PathVariable String simulationId) throws JsonProcessingException {
    }


}
