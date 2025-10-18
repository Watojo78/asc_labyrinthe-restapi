package com.gilles.labyrinthe.commons.config;

import com.gilles.labyrinthe.commons.properties.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@RequiredArgsConstructor
public class CorsConfig {
    private final AppProperties properties;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedMethods(Arrays.asList(properties.getCors().getAllowedMethods()));
        configuration.setAllowedHeaders(Arrays.asList(properties.getCors().getAllowedHeaders()));
        configuration.setAllowedOriginPatterns(Arrays.asList(properties.getCors().getAllowedOrigins()));
        configuration.setExposedHeaders(Arrays.asList(properties.getCors().getExposedHeaders()));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);


        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
