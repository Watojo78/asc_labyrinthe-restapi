package com.gilles.labyrinthe.labyrinthe.services;

import com.gilles.labyrinthe.dtos.Edge;
import com.gilles.labyrinthe.dtos.UnionFind;
import com.gilles.labyrinthe.labyrinthe.dtos.*;
import com.gilles.labyrinthe.labyrinthe.entities.Labyrinthe;
import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheMouse;
import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheResource;
import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheTile;
import com.gilles.labyrinthe.labyrinthe.queries.LabyrintheQuery;
import com.gilles.labyrinthe.labyrinthe.repositories.LabyrintheMouseRepository;
import com.gilles.labyrinthe.labyrinthe.repositories.LabyrintheRepository;
import com.gilles.labyrinthe.labyrinthe.repositories.LabyrintheResourceRepository;
import com.gilles.labyrinthe.labyrinthe.repositories.LabyrintheTileRepository;
import com.gilles.labyrinthe.simulations.entities.Simulation;
import com.gilles.labyrinthe.simulations.entities.SimulationMouse;
import com.gilles.labyrinthe.simulations.entities.SimulationResource;
import com.gilles.labyrinthe.simulations.repositories.SimulationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@RequiredArgsConstructor
public class LabyrintheService {
    private final LabyrintheRepository labyrintheRepository;
    private final LabyrintheTileRepository labyrintheTileRepository;
    private final LabyrintheMouseRepository labyrintheMouseRepository;
    private final LabyrintheResourceRepository labyrintheResourceRepository;
    private final LabyrintheMouseService labyrintheMouseService;
    private final LabyrintheResourceService labyrintheResourceService;
    private final SimulationRepository simulationRepository;


    public Page<LabyrintheInfo> listPaged(LabyrintheQuery query) {
        return labyrintheRepository.getSoft(query.toPageRequest());
    }


    public Labyrinthe generateLabyrinthe(LabyrintheRegister register) {
        if (existWithSameName(register.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce nom existe déja");
        }
        Labyrinthe labyrinthe = new Labyrinthe();
        labyrinthe.setName(Objects.isNull(register.getName()) ? "Labyrinthe_" + System.currentTimeMillis() : register.getName());
        labyrinthe.setRows(register.getRows());
        labyrinthe.setCols(register.getCols());
        labyrinthe.setTiles(generateTiles(labyrinthe));
        return labyrintheRepository.save(labyrinthe);
    }


    private boolean existWithSameName(String name) {
        return labyrintheRepository.existsByName(name);
    }


    private List<LabyrintheTile> generateTiles(Labyrinthe labyrinthe) {
        ArrayList<LabyrintheTile> labyrintheTiles = new java.util.ArrayList<>(List.of());
        for (int i = 0; i < labyrinthe.getRows(); i++) {
            for (int j = 0; j < labyrinthe.getCols(); j++) {
                LabyrintheTile tile = new LabyrintheTile();
                tile.setLabyrinthe(labyrinthe);
                tile.setRow(i);
                tile.setCol(j);

                tile.setNorthWall(true);
                tile.setSouthWall(true);
                tile.setWestWall(true);
                tile.setEastWall(true);

                labyrintheTiles.add(tile);
            }
        }
        generateMazeKruskal(labyrintheTiles, labyrinthe.getRows(), labyrinthe.getCols());
        return labyrintheTiles;
    }


    public void generateMazeKruskal(List<LabyrintheTile> tiles, int rows, int cols) {
        UnionFind uf = new UnionFind();

        // Initialisation des ensembles
        for (LabyrintheTile tile : tiles) {
            uf.makeSet(tile);
        }

        // Création de la liste des murs internes
        List<Edge> edges = new ArrayList<>();
        for (LabyrintheTile tile : tiles) {
            int i = tile.getRow();
            int j = tile.getCol();

            // mur Est
            if (j < cols - 1) {
                edges.add(new Edge(tile, getTile(tiles, i, j + 1, cols)));
            }
            // mur Sud
            if (i < rows - 1) {
                edges.add(new Edge(tile, getTile(tiles, i + 1, j, cols)));
            }
        }

        // Mélanger aléatoirement les murs
        Collections.shuffle(edges);

        // Parcours des murs
        for (Edge e : edges) {
            if (uf.find(e.a()) != uf.find(e.b())) {
                // Supprimer le mur entre e.a et e.b
                removeWall(e.a(), e.b());

                // Union des ensembles
                uf.union(e.a(), e.b());
            }
        }
    }

    // Helper pour récupérer une tuile
    private LabyrintheTile getTile(List<LabyrintheTile> tiles, int row, int col, int cols) {
        return tiles.get(row * cols + col);
    }

    // Supprimer le mur entre deux cases voisines
    private void removeWall(LabyrintheTile a, LabyrintheTile b) {
        if (a.getRow() == b.getRow()) {
            // même ligne
            if (a.getCol() < b.getCol()) {
                a.setEastWall(false);
                b.setWestWall(false);
            } else {
                a.setWestWall(false);
                b.setEastWall(false);
            }
        } else {
            // même colonne
            if (a.getRow() < b.getRow()) {
                a.setSouthWall(false);
                b.setNorthWall(false);
            } else {
                a.setNorthWall(false);
                b.setSouthWall(false);
            }
        }
    }


    public void displayLabyrinth(List<LabyrintheTile> tiles, int rows, int cols) {
        for (int i = 0; i < rows; i++) {
            // Première ligne : les murs du nord
            for (int j = 0; j < cols; j++) {
                LabyrintheTile tile = getTile(tiles, i, j, cols);
                System.out.print("+");
                if (tile.isNorthWall()) {
                    System.out.print("---");
                } else {
                    System.out.print("   ");
                }
            }
            System.out.println("+");

            // Deuxième ligne : les murs Ouest et Est
            for (int j = 0; j < cols; j++) {
                LabyrintheTile tile = getTile(tiles, i, j, cols);
                if (tile.isWestWall()) {
                    System.out.print("|");
                } else {
                    System.out.print(" ");
                }
                System.out.print("   ");
            }

            // Mur Est de la dernière case
            LabyrintheTile lastTile = getTile(tiles, i, cols - 1, cols);
            if (lastTile.isEastWall()) {
                System.out.println("|");
            } else {
                System.out.println(" ");
            }
        }

        // Dernière ligne (murs Sud)
        for (int j = 0; j < cols; j++) {
            LabyrintheTile tile = getTile(tiles, rows - 1, j, cols);
            System.out.print("+");
            if (tile.isSouthWall()) {
                System.out.print("---");
            } else {
                System.out.print("   ");
            }
        }
        System.out.println("+");
    }

    public Optional<Labyrinthe> getById(String id) {
        return labyrintheRepository.findById(id);
    }

    public Labyrinthe getLabyrintheByIdOrThrow(String id) {
        return labyrintheRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Labyrinthe non trouvé"));
    }
    public LabyrintheFullInfo getLabyrintheDetailsByIdOrThrow(String id) {
        return labyrintheRepository.getFullDetails(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Labyrinthe non trouvé"));
    }


    public void deleteLabyrinthe(String id) {
        Labyrinthe labyrinthe = getLabyrintheByIdOrThrow(id);
        labyrintheRepository.delete(labyrinthe);
    }


    public void checkIfTileIsFree(int row, int col, Labyrinthe labyrinthe, String mouseId, String resourceId) {
        if (row < 0 || row >= labyrinthe.getRows()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La ligne est hors limites");
        }
        if (col < 0 || col >= labyrinthe.getCols()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La colonne est hors limites");
        }

        boolean mousePresent;
        boolean resourcePresent;

        if (mouseId == null) {
            mousePresent = labyrintheMouseRepository.existsByLabyrintheAndRowAndCol(labyrinthe, row, col);
        } else {
            mousePresent = labyrintheMouseRepository.existsByLabyrintheAndRowAndColAndIdNot(labyrinthe, row, col, mouseId);
        }

        if (resourceId == null) {
            resourcePresent = labyrintheResourceRepository.existsByLabyrintheAndRowAndCol(labyrinthe, row, col);
        } else {
            resourcePresent = labyrintheResourceRepository.existsByLabyrintheAndRowAndColAndIdNot(labyrinthe, row, col, resourceId);
        }

        if (mousePresent || resourcePresent) {
            throw new ResponseStatusException(HttpStatus.PRECONDITION_FAILED, "Cette case est déjà occupée");
        }
    }


    public LabyrintheMouse addMouseToLabyrinthe(LabyrintheMouseRegister labyrintheMouseRegister, String labyrintheId) {
        checkIfTileIsFree(labyrintheMouseRegister.getRow(), labyrintheMouseRegister.getCol(), getLabyrintheByIdOrThrow(labyrintheId), null, null);
        return labyrintheMouseService.addMouseToLabyrinthe(labyrintheMouseRegister, getLabyrintheByIdOrThrow(labyrintheId));
    }


    public void deleteMouseFromLabyrinthe(String mouseId, String labyrintheId) {
        labyrintheMouseService.deleteMouseFromLabyrinthe(mouseId, labyrintheId);
    }

    public LabyrintheMouse updateMouseInLabyrinthe(LabyrintheMouseRegister labyrintheMouseRegister, String mouseId, String labyrintheId) {
        Labyrinthe labyrinthe = getLabyrintheByIdOrThrow(labyrintheId);
        checkIfTileIsFree(labyrintheMouseRegister.getRow(), labyrintheMouseRegister.getCol(), labyrinthe, mouseId, null);
        return labyrintheMouseService.updateMouseInLabyrinthe(labyrintheMouseRegister, mouseId, labyrintheId);
    }

    public LabyrintheResource addResourceToLabyrinthe(LabyrintheResourceRegister labyrintheResourceRegister, String labyrintheId) {
        Labyrinthe labyrinthe = getLabyrintheByIdOrThrow(labyrintheId);
        checkIfTileIsFree(labyrintheResourceRegister.getRow(), labyrintheResourceRegister.getCol(), labyrinthe, null, null);
        return labyrintheResourceService.addResourceToLabyrinthe(labyrintheResourceRegister, labyrinthe);
    }

    public void deleteResourceFromLabyrinthe(String resourceId, String labyrintheId) {
        labyrintheResourceService.deleteResourceFromLabyrinthe(resourceId, labyrintheId);
    }

    public LabyrintheResource updateResourceInLabyrinthe(LabyrintheResourceRegister labyrintheResourceRegister, String resourceId, String labyrintheId) {
        Labyrinthe labyrinthe = getLabyrintheByIdOrThrow(labyrintheId);
        checkIfTileIsFree(labyrintheResourceRegister.getRow(), labyrintheResourceRegister.getCol(), labyrinthe, null, resourceId);
        return labyrintheResourceService.updateResourceInLabyrinthe(labyrintheResourceRegister, resourceId, labyrintheId);
    }


    @Transactional
    public Simulation startSimulation(String labyrintheId) {
        Labyrinthe labyrinthe = getLabyrintheByIdOrThrow(labyrintheId);
        if (labyrinthe.isInSimulation()) {
            throw new ResponseStatusException(HttpStatus.PRECONDITION_FAILED, "Une simulation est déja en cours sur ce labyrinthe");
        }
        Simulation simulation = new Simulation();
        BeanUtils.copyProperties(labyrinthe, simulation);
        simulation.setState(Simulation.State.WAITING);
        simulation.setLabyrinthe(labyrinthe);
        simulation.setName(String.format("Simulation_%s_%d", labyrinthe.getName(), System.currentTimeMillis()));
        Set<SimulationResource> set = new HashSet<>();
        for (LabyrintheResource resource : labyrinthe.getResources()) {
            SimulationResource simulationResource = new SimulationResource();
            BeanUtils.copyProperties(resource, simulationResource);
            simulationResource.setSimulation(simulation);
            set.add(simulationResource);
        }
        simulation.setResources(set);
        Set<SimulationMouse> mouses = new HashSet<>();
        for (LabyrintheMouse mouse : labyrinthe.getMouses()) {
            SimulationMouse simulationMouse = new SimulationMouse();
            BeanUtils.copyProperties(mouse, simulationMouse);
            simulationMouse.setSimulation(simulation);
            mouses.add(simulationMouse);
        }
        simulation.setMouses(mouses);
        simulation = simulationRepository.save(simulation);
        labyrinthe.setCurrentSimulation(simulation);
        labyrintheRepository.save(labyrinthe);
        return simulation;
    }


}
