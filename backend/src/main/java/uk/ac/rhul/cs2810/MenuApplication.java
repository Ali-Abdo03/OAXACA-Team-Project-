package uk.ac.rhul.cs2810;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The main class for the Restaurant Menu application.
 * It initializes and runs the Spring Boot application.
 */

@SpringBootApplication
public class MenuApplication {

  /**
   * The main method that starts the Spring Boot application.
   *
   * @param args command-line arguments passed during application startup
   */

  public static void main(String[] args) {
    SpringApplication.run(MenuApplication.class, args);
  }
}