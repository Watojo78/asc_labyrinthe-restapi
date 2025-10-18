package com.gilles.labyrinthe.commons.config;

import com.gilles.labyrinthe.commons.properties.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@RequiredArgsConstructor
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private final AppProperties properties;

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-simulation")
                .setAllowedOriginPatterns(properties.getCors().getAllowedOrigins())
                .withSockJS();
    }


    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Préfixe pour envoyer des messages depuis le backend vers le frontend
        registry.enableSimpleBroker("/topic");

        // Préfixe pour envoyer des messages du frontend vers le backend (si besoin)
        registry.setApplicationDestinationPrefixes("/app");
    }


}