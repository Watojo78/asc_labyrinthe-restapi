package com.gilles.labyrinthe.commons.config;

import com.gilles.labyrinthe.commons.properties.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class RawWebSocketConfig implements WebSocketConfigurer {
    private final WebSocketIAHandler webSocketIAHandler;
    private final AppProperties properties;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(webSocketIAHandler, "/ws-bot")
                .setAllowedOriginPatterns(properties.getCors().getAllowedOrigins())
                .withSockJS()
        ;
    }
}