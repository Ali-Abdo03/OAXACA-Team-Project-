package uk.ac.rhul.cs2810;
import java.sql.*;


/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) {
        //System.out.println("Hello World!");
        String jdbcUrl = "jdbc:mysql://localhost:3306/restaurant";
        String username = "root";
        String password = "";

        try (Connection connection = DriverManager.getConnection(jdbcUrl, username, password)) {
            System.out.println("Successfully connected to database");
        } catch (SQLException e) {
            System.out.println("Failed to connect to database");
            e.printStackTrace();
        }
    }
}
