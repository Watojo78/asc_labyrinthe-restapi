package com.gilles.labyrinthe.commons.config;

import com.gilles.labyrinthe.simulations.engines.SimulationMove;
import com.gilles.labyrinthe.simulations.services.SimulationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.configurationprocessor.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Service
@Slf4j
@RequiredArgsConstructor
public class WebSocketIAHandler extends TextWebSocketHandler {
    private final SimulationService simulationService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        if(!simulationService.isSimulationIsInValidStateForConnection()){
            session.close();
        }
    }


    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        JSONObject data = new JSONObject(message.getPayload());
        log.info("Received message: {} {}", data, data.getString("type") );
        switch (data.getString("type")) {
            case "register":
                simulationService.registerIA(session,  data.getString("mouse"));
                return;
            case "unregister":
                simulationService.unregisterIA(session);
                return;
            case "action":
                simulationService.registerAction(session, SimulationMove.valueOf(data.getString("move")));
                return;
            default:
                session.close();
        }
    }


}
