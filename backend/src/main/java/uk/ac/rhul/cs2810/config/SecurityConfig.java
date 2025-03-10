package uk.ac.rhul.cs2810.config;

import static org.springframework.security.config.Customizer.withDefaults;

import java.util.Arrays;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Configuration class for security settings.
 */
@Configuration
public class SecurityConfig {

  /**
   * Configures the HTTP security settings for the application.
   * Disables CSRF protection and enables CORS with default settings.
   *
   * @param http the {@link HttpSecurity} object to configure
   * @return a configured {@link SecurityFilterChain} object
   * @throws Exception if an error occurs during configuration
   */
  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http.csrf((csrf) -> csrf.disable()).cors(withDefaults());
    http.authorizeHttpRequests(auth -> auth
        // H2 Console access
        .requestMatchers("/h2-console/**").permitAll()
        
        // Authentication endpoints
        .requestMatchers("/api/auth/**").permitAll()
        .requestMatchers("/auth/**").permitAll()
        
        // Menu endpoints
        .requestMatchers(HttpMethod.GET, "/menu", "/menu/**").permitAll()
        .requestMatchers(HttpMethod.POST, "/menu").permitAll()
        
        // Customer-facing order endpoints
        .requestMatchers(HttpMethod.POST, "/orders").permitAll() // Allow customers to place orders
        
        // Waiter-facing order endpoints
        // When implementing authentication, these would be restricted to waiters (role value 1)
        .requestMatchers(HttpMethod.GET, "/orders", "/orders/**").permitAll()
        .requestMatchers(HttpMethod.PUT, "/orders/**").permitAll()
        
        // For now, allow all requests (remove this line when implementing authentication)
        .anyRequest().permitAll())
        
        // H2 Console frame options
        .headers(headers -> headers.frameOptions(
           HeadersConfigurer.FrameOptionsConfig::sameOrigin));
    return http.build();
  }

  /**
   * Configures Cross-Origin Resource Sharing (CORS) settings for the application.
   * Allows all origins, headers, and methods without requiring credentials.
   *
   * @return a {@link CorsConfigurationSource} with the configured CORS settings
   */
  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(Arrays.asList("http://localhost:3000")); // Explicitly allow frontend origin
    config.setAllowedMethods(Arrays.asList("GET", "POST",
        "PUT", "DELETE", "OPTIONS")); // Explicitly list methods
    config.setAllowedHeaders(Arrays.asList("*")); // Allow all headers
    config.setExposedHeaders(Arrays.asList("Authorization")); // Expose headers if needed
    config.setAllowCredentials(true); // Allow credentials (e.g., cookies, if used)
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
  }
}

