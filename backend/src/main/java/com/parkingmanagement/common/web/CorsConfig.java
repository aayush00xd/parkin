package com.parkingmanagement.common.web;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.*;

@Configuration
public class CorsConfig {
    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.allowed-origin:http://localhost}") String allowedOrigin){
        CorsConfiguration configuration=new CorsConfiguration();configuration.setAllowedOrigins(List.of(allowedOrigin));configuration.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));configuration.setAllowedHeaders(List.of("Authorization","Content-Type","X-Correlation-ID","X-Idempotency-Key"));configuration.setExposedHeaders(List.of("X-Correlation-ID"));configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source=new UrlBasedCorsConfigurationSource();source.registerCorsConfiguration("/api/**",configuration);source.registerCorsConfiguration("/ws/**",configuration);return source;
    }
}
