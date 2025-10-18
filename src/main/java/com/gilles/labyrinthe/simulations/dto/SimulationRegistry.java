package com.gilles.labyrinthe.simulations.dto;

import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheTile;
import com.gilles.labyrinthe.simulations.engines.RunningSimulation;
import com.gilles.labyrinthe.simulations.engines.RunningSimulationMove;
import com.gilles.labyrinthe.simulations.engines.RunningSimulationTile;
import com.gilles.labyrinthe.simulations.engines.SimulationMove;
import com.gilles.labyrinthe.simulations.entities.Simulation;
import com.gilles.labyrinthe.simulations.entities.SimulationMouse;
import com.gilles.labyrinthe.simulations.entities.SimulationResource;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.misc.Pair;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

@Slf4j
@Component
@Getter
@Setter
public class SimulationRegistry {
    private Simulation simulation;
    private RunningSimulation runningSimulation;

    private ConcurrentHashMap<String, WebSocketSession> registeredIAForMouse = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, SimulationMouse> connectedMouses = new ConcurrentHashMap<>();


    public final BlockingQueue<RunningSimulationMove> runningSimulationMoveQueue = new LinkedBlockingQueue<>();

    int aroundFactor =  4;

    public boolean hasRegisteredIAForMouse(String mouseId) {
        return registeredIAForMouse.containsKey(mouseId);
    }

    public boolean isSessionAlreadyRegistered(WebSocketSession session) {
        return registeredIAForMouse.containsValue(session);
    }


    public boolean isRunning(){
        return  simulation.getState() == Simulation.State.RUNNING;
    }


    public boolean isRegisteredSessionForMouse(WebSocketSession session) {
        return registeredIAForMouse.containsValue(session);
    }

    public String getMouseIdBySession(WebSocketSession session) {
        return registeredIAForMouse.entrySet().parallelStream().
                filter(entry -> entry.getValue().getId().equals(session.getId()))
                .findFirst().orElse(null).getKey();
    }




    public  String removeSessionIfExist(WebSocketSession session) {
       String mouseId = getMouseIdBySession(session);
       if(Objects.nonNull(mouseId)) {
           connectedMouses.remove(mouseId);
           registeredIAForMouse.remove(mouseId);
       }
       return mouseId;
    }


    public void registerMouseIA(String mouseId, WebSocketSession session) {
        SimulationMouse simulationMouse = simulation.getMouses().stream()
                .filter(mouse -> mouse.getId().equals(mouseId)).findFirst().orElse(null);
        if (Objects.isNull(simulationMouse)) return;
        registeredIAForMouse.putIfAbsent(mouseId, session);
        connectedMouses.putIfAbsent(mouseId, simulation.getMouses().stream()
                .filter(mouse -> mouse.getId().equals(mouseId))
                .findFirst().orElse(null));
    }

    public boolean isAllMouseIAConnected() {
        return simulation.getMouses().stream().allMatch(mouse -> registeredIAForMouse.containsKey(mouse.getId()));
    }


    public void buildRunningSimulation() {
        runningSimulation = new RunningSimulation();
        RunningSimulationTile[][] tiles = new RunningSimulationTile[simulation.getLabyrinthe().getRows()][simulation.getLabyrinthe().getCols()];
        for (LabyrintheTile tile: simulation.getLabyrinthe().getTiles()) {
            tiles[tile.getRow()][tile.getCol()] = new RunningSimulationTile(
                    tile.getRow(), tile.getCol(),
                    tile.isNorthWall(), tile.isSouthWall(),  tile.isEastWall(), tile.isWestWall(),
                    null
            );
        }
        for (SimulationMouse mouse : connectedMouses.values()) {
            int row = mouse.getRow();
            int col = mouse.getCol();
            tiles[row][col].setItem(mouse);
        }

        for (SimulationResource resource : simulation.getResources()) {
            int row = resource.getRow();
            int col = resource.getCol();
            tiles[row][col].setItem(resource);
        }
        runningSimulation.setTiles(tiles);
    }

    public List<RunningSimulationTile> getAroundMouse(int row, int col){
        List<RunningSimulationTile> aroundTiles = new ArrayList<>();
        for ( int i = Math.max(0, row - aroundFactor) ; i < Math.min(row + aroundFactor, simulation.getRows()) ; i++ ) {
            aroundTiles.addAll(Arrays.asList(runningSimulation.getTiles()[i])
                    .subList(Math.max(0, col - aroundFactor), Math.min(col + aroundFactor + 1, simulation.getCols())));
        }
        return aroundTiles;

    }

    public void notifyMouseIA(String mouseId, String  event) throws IOException {
        log.info("Sending message to IA for mouse {}", mouseId);
        registeredIAForMouse.get(mouseId).sendMessage(new TextMessage(event));
    }

    public Pair<Integer, Integer> moveMouseAccordingToMove(RunningSimulationMove move) {
        int x = move.getMove().row + move.getSimulationMouse().getRow();
        int y = move.getMove().col + move.getSimulationMouse().getCol();

        if( x < 0 || x >= simulation.getRows() || y < 0 || y >= simulation.getCols() ){
            return  new Pair<>(move.getSimulationMouse().getRow(), move.getSimulationMouse().getCol());
        }

        var currentTile = runningSimulation.getTiles()[move.getSimulationMouse().getRow()][move.getSimulationMouse().getCol()];
        var nextTile = runningSimulation.getTiles()[x][y];

        if( nextTile != null && nextTile.getItem() == null &&  currentTile.isOpenAt(move)){
            move.getSimulationMouse().setRow(x);
            move.getSimulationMouse().setCol(y);
            nextTile.setItem(move.getSimulationMouse());

            currentTile.setItem(null);

            return new Pair<>(x, y);
        }
        return  new Pair<>(move.getSimulationMouse().getRow(), move.getSimulationMouse().getCol());
     }


    public void registerAction(WebSocketSession session, SimulationMove move) {
        SimulationMouse mouse = connectedMouses.get(getMouseIdBySession(session));
        runningSimulationMoveQueue.add(new RunningSimulationMove(
                mouse,
                move
        ));
    }
}
