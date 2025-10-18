package com.gilles.labyrinthe.simulations.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gilles.labyrinthe.simulations.dto.SimulationEvent;
import com.gilles.labyrinthe.simulations.dto.SimulationFullInfo;
import com.gilles.labyrinthe.simulations.dto.SimulationMouseState;
import com.gilles.labyrinthe.simulations.dto.SimulationRegistry;
import com.gilles.labyrinthe.simulations.dto.enums.SimulationMessageType;
import com.gilles.labyrinthe.simulations.engines.*;
import com.gilles.labyrinthe.simulations.entities.Simulation;
import com.gilles.labyrinthe.simulations.entities.SimulationMouse;
import com.gilles.labyrinthe.simulations.repositories.SimulationRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.misc.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Service
@RequiredArgsConstructor
@Slf4j
public class SimulationService {
    private final SimulationRepository simulationRepository;
    private final SimpMessagingTemplate simpMessagingTemplate;
    private final SimulationRegistry simulationRegistry;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();


    public Simulation getSimulationByIdOrThrow(String id) {
        return simulationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Simulation not found"));
    }

    public SimulationFullInfo getSimulationFullDetailByIdOrThrow(String id) {
        return simulationRepository.getFullDetails(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Simulation not found"));
    }


    @SneakyThrows()
    public void sendMessage(String destination, Object message) {
        simpMessagingTemplate.convertAndSend(destination, objectMapper.writeValueAsString(message));
    }


    @Async
    protected void runSimulationAsTour() throws InterruptedException {
        while (simulationRegistry.isRunning()) {

        }
    }



    protected void runSimulation()  {
       try {
           log.info("Simulation started");
           int iteration = 0;
           sendInitialPositionToIA();
           while (simulationRegistry.isRunning()) {
               iteration++;
               var actionToPerform = simulationRegistry.runningSimulationMoveQueue.take();
               performAction(actionToPerform);
           }
       } catch (Exception e) {
           log.error("Simulation error", e);

       }
    }

    void sendInitialPositionToIA() throws IOException {
        for (SimulationMouse mouse : simulationRegistry.getConnectedMouses().values()) {
            notifyRelativeIA(mouse, new Pair<>(mouse.getRow(), mouse.getCol()));
        }
    }

    void performAction(RunningSimulationMove move) throws IOException {
        var result = simulationRegistry.moveMouseAccordingToMove(move);
        notifyRelativeIA(move.getSimulationMouse(), result);
        notifyCurrentSimulation(
                new SimulationEvent(
                        new SimulationMouseMoveEvent(
                                move.getSimulationMouse().getId(),
                                move.getSimulationMouse().getRow(),
                                move.getSimulationMouse().getCol(),
                                move.getMove()
                        ),
                        SimulationMessageType.MOUSE_MOVE_EVENT
                )
        );
    }

    void notifyRelativeIA(SimulationMouse mouse, Pair<Integer, Integer> result) throws IOException {
        List<RunningSimulationTile> around = simulationRegistry.getAroundMouse(result.a, result.b);
        simulationRegistry.notifyMouseIA(
                mouse.getId(),
                objectMapper.writeValueAsString(new SimulationEvent( new SimulationMouseState(
                        around,
                        mouse,
                        simulationRegistry.getAroundFactor()
                ), SimulationMessageType.MOUSE_MOVE_EVENT))
        );
    }


    @PostConstruct
    public void loadWaitingSimulation() {
        simulationRepository.findByState(Simulation.State.WAITING).ifPresent(simulationRegistry::setSimulation);
    }

    public boolean isSimulationIsInValidStateForConnection() {
        return Objects.nonNull(simulationRegistry.getSimulation()) &&
                simulationRegistry.getSimulation().getState() == Simulation.State.WAITING;
    }


    public boolean isSimulationIsInValidStateForStart() {
        return Objects.nonNull(simulationRegistry.getSimulation()) &&
                simulationRegistry.getSimulation().getState() == Simulation.State.READY;
    }

    private boolean isCurrentSimulationContainMouse(String mouseId) {
        return simulationRegistry.getSimulation().getMouses().stream()
                .anyMatch(mouse -> mouse.getId().equals(mouseId));
    }

    public void registerIA(WebSocketSession session, String mouseId) {
        if (simulationRegistry.isSessionAlreadyRegistered(session)) {
            return;
        }
        if (!isCurrentSimulationContainMouse(mouseId) || simulationRegistry.hasRegisteredIAForMouse(mouseId)) {
            closeWebSocketSession(session);
            return;
        }
        simulationRegistry.registerMouseIA(mouseId, session);
        notifyCurrentSimulation(new SimulationEvent(mouseId, SimulationMessageType.MOUSE_CONNECTION_EVENT));
        if (isAllMouseIAConnected()) {
            simulationRegistry.getSimulation().setState(Simulation.State.READY);
            notifyCurrentSimulation(new SimulationEvent(null, SimulationMessageType.SIMULATION_CAN_START_EVENT));
        }
    }

    public void startSimulation() {
        if (!(isAllMouseIAConnected() && isSimulationIsInValidStateForStart())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Impossible de lancer la simulation");
        }
        simulationRegistry.getSimulation().setState(Simulation.State.RUNNING);
        simulationRegistry.buildRunningSimulation();
        notifyCurrentSimulation(new SimulationEvent(null, SimulationMessageType.SIMULATION_START_EVENT));

        executor.execute(this::runSimulation);
    }

    public void unregisterIA(WebSocketSession session) {
        String mouseId = simulationRegistry.removeSessionIfExist(session);
        closeWebSocketSession(session);
        notifyCurrentSimulation(new SimulationEvent(mouseId, SimulationMessageType.MOUSE_DISCONNECTION_EVENT));
    }


    @SneakyThrows
    private void closeWebSocketSession(WebSocketSession session) {
        session.close();
    }

    public void notifyCurrentSimulation(Object message) {
        String destination = "/topic/simulation/" + simulationRegistry.getSimulation().getId() + "/state";
        this.sendMessage(destination, message);
    }

    public boolean isAllMouseIAConnected() {
        return simulationRegistry.isAllMouseIAConnected();
    }

    public void registerAction(WebSocketSession session, SimulationMove move) {
        simulationRegistry.registerAction(session, move);
    }
}
