package uk.ac.rhul.cs2810.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * This class handles the configuration for REST services.
 */

@Configuration
public class RestConfiguration implements WebMvcConfigurer {

  @Override
    public void addCorsMappings(CorsRegistry registry) {
    // Enable CORS for all endpoints under /api/*
    registry.addMapping("/api/**")
              .allowedOrigins("http://localhost:3000")  // React frontend URL (adjust if needed)
              .allowedMethods("GET", "POST", "PUT", "DELETE")  // Allow these methods
              .allowCredentials(true);  // Allow sending credentials (cookies, etc.)
  }
}