package com.gilles.labyrinthe.commons.properties;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "app")
@Data
@Component
public class AppProperties {
    private JWT jwt;
    private Cors cors;


    @Getter
    @Setter
    public static class JWT {
        private String secret;
        private long jwtExpirationMs;
        private long refreshExpirationMs;
    }

    @Getter
    @Setter
    public static class Cors {
        private String[] allowedOrigins;
        private String[] allowedMethods;
        private String[] allowedHeaders;
        private String[] exposedHeaders;
    }
}
