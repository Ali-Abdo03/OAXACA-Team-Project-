package uk.ac.rhul.cs2810.config;

import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

/**
 * Configuration class for Jackson JSON serialization. Configures the ObjectMapper used by Spring to
 * convert objects to JSON.
 */
@Configuration
public class JacksonConfig {

  /**
   * Creates and configures the ObjectMapper bean used for JSON serialization.
   *
   * @return a configured Jackson2ObjectMapperBuilder
   */
  @Bean
  public Jackson2ObjectMapperBuilder objectMapperBuilder() {
    Jackson2ObjectMapperBuilder builder = new Jackson2ObjectMapperBuilder();
    builder.featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    builder.failOnEmptyBeans(false);
    return builder;
  }
}