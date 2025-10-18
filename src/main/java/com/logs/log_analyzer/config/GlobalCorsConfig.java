package com.logs.log_analyzer.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sets up the rules for which web browsers can talk to our API.
 * This prevents random websites from making requests to our backend.
 */
@Configuration
public class GlobalCorsConfig implements WebMvcConfigurer {

    /**
     * Defines who can access our API and how:
     * - Our frontend running on localhost:8081
     * - Standard HTTP methods (GET, POST, etc.)
     * - All types of request headers
     * - With credentials like cookies allowed
     * - Settings cached for 1 hour (3600 seconds)
     *
     * Also gives special access to error endpoints.
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // Main API endpoints - full access for our frontend
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:8081")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);

        // Error endpoints - read-only access
        registry.addMapping("/error")
                .allowedOrigins("http://localhost:8081")
                .allowedMethods("GET")
                .allowedHeaders("*");
    }
}