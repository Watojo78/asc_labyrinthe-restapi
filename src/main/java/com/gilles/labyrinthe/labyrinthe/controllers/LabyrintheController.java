package com.gilles.labyrinthe.labyrinthe.controllers;

import com.gilles.labyrinthe.labyrinthe.dtos.*;
import com.gilles.labyrinthe.labyrinthe.entities.Labyrinthe;
import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheMouse;
import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheResource;
import com.gilles.labyrinthe.labyrinthe.queries.LabyrintheQuery;
import com.gilles.labyrinthe.labyrinthe.services.LabyrintheService;
import com.gilles.labyrinthe.simulations.entities.Simulation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/labyrinthes")
@Tag(name = "Labyrinthe", description = "API de gestion des labyrinthes")
@RequiredArgsConstructor
@Validated
public class LabyrintheController {
    private final LabyrintheService labyrintheService;

    @GetMapping
    @Operation(summary = "Liste paginée des labyrinthes", description = "Retourne la liste paginée des labyrinthes.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée")
    })
    public Page<LabyrintheInfo> list(LabyrintheQuery query) {
        return labyrintheService.listPaged(query);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un labyrinthe", description = "Retourne un labyrinthe par son identifiant.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Labyrinthe trouvé"
                    , content = @Content(schema = @Schema(implementation = Labyrinthe.class))),
            @ApiResponse(responseCode = "404", description = "Labyrinthe non trouvé", content = @Content)
    })
    public LabyrintheFullInfo get(@PathVariable String id) {
        return labyrintheService.getLabyrintheDetailsByIdOrThrow(id);
    }

    @PostMapping
    @Operation(summary = "Créer un labyrinthe", description = "Génère un nouveau labyrinthe.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Labyrinthe créé",
                    content = @Content(schema = @Schema(implementation = Labyrinthe.class)))
    })
    public Labyrinthe create(@RequestBody LabyrintheRegister register) {
        return labyrintheService.generateLabyrinthe(register);
    }


    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un labyrinthe", description = "Supprime un labyrinthe par son identifiant.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Labyrinthe supprimé"),
            @ApiResponse(responseCode = "404", description = "Labyrinthe non trouvé", content = @Content)
    })
    public ResponseEntity<Void> delete(@PathVariable String id) {
        labyrintheService.deleteLabyrinthe(id);
        return ResponseEntity.noContent().build();
    }


    @PostMapping("/{labyrintheId}/mouse")
    @Operation(summary = "Ajouter une souris", description = "AJoute une souris au labyrinthe dont l'id est spécifié")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "404", description = "Labyrinthe non trouvé", content = @Content)
    })
    @Tag(name = "LabyrintheMouse", description = "API de gestion des souris")
    public LabyrintheMouse addMouse(@PathVariable String labyrintheId,
                                    @RequestBody LabyrintheMouseRegister labyrintheMouseRegister) {
        return labyrintheService.addMouseToLabyrinthe(labyrintheMouseRegister, labyrintheId);
    }

    @DeleteMapping("/{labyrintheId}/mouse/{mouseId}")
    @Operation(summary = "Supprimer une souris", description = "Supprime une souris par son identifiant dans le labyrinthe")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Souris supprimé du labyrinthe"),
            @ApiResponse(responseCode = "404", description = "Souris non trouvée", content = @Content)
    })
    @Tag(name = "LabyrintheMouse", description = "API de gestion des souris")

    public ResponseEntity<Void> deleteMouse(@PathVariable String labyrintheId, @PathVariable String mouseId) {
        labyrintheService.deleteMouseFromLabyrinthe(mouseId, labyrintheId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{labyrintheId}/mouse/{mouseId}")
    @Operation(summary = "Modifier une souris", description = "Modifier une souris au labyrinthe dont l'id est spécifié")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "404", description = "Labyrinthe non trouvé", content = @Content)
    })
    @Tag(name = "LabyrintheMouse", description = "API de gestion des souris")
    public LabyrintheMouse updateMouse(@PathVariable String labyrintheId, @PathVariable String mouseId,
                                       @RequestBody LabyrintheMouseRegister labyrintheMouseRegister) {
        return labyrintheService.updateMouseInLabyrinthe(labyrintheMouseRegister, mouseId, labyrintheId);
    }


    @PostMapping("/{labyrintheId}/resource")
    @Operation(summary = "Ajouter une ressource", description = "Ajoute une ressource au labyrinthe dont l'id est spécifié")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "404", description = "Labyrinthe non trouvé", content = @Content)
    })
    @Tag(name = "LabyrintheResource", description = "API de gestion des ressource")
    public LabyrintheResource addResource(@PathVariable String labyrintheId,
                                          @RequestBody LabyrintheResourceRegister labyrintheResourceRegister) {
        return labyrintheService.addResourceToLabyrinthe(labyrintheResourceRegister, labyrintheId);
    }

    @DeleteMapping("/{labyrintheId}/resource/{resourceId}")
    @Operation(summary = "Supprimer un labyrinthe",
            description = "Supprime une resource par son identifiant dans le labyrinthe")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Ressource supprimé du labyrinthe"),
            @ApiResponse(responseCode = "404", description = "Ressource non trouvée", content = @Content)
    })
    @Tag(name = "LabyrintheResource", description = "API de gestion des resources")

    public ResponseEntity<Void> deleteResource(@PathVariable String labyrintheId,
                                               @PathVariable String resourceId) {
        labyrintheService.deleteResourceFromLabyrinthe(resourceId, labyrintheId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{labyrintheId}/resource/{resourceId}")
    @Operation(summary = "Modifier une resource", description = "Modifier une resource au labyrinthe dont l'id est spécifié")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "404", description = "Labyrinthe non trouvé", content = @Content)
    })
    @Tag(name = "LabyrintheResource", description = "API de gestion des resources")
    public LabyrintheResource updateResource(@PathVariable String labyrintheId, @PathVariable String resourceId,
                                             @RequestBody LabyrintheResourceRegister labyrintheResourceRegister) {
        return labyrintheService.updateResourceInLabyrinthe(labyrintheResourceRegister, resourceId, labyrintheId);
    }

    @Operation(summary = "Start a simulation", description = "Start a simulation in waiting state")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Simulation créée avec succès ",
                    content = @Content(schema = @Schema(implementation = Simulation.class)))
    })
    @PostMapping("/{labyrintheId}/simulation")
    public Simulation create(@PathVariable String labyrintheId) {
        return labyrintheService.startSimulation(labyrintheId);
    }


}
