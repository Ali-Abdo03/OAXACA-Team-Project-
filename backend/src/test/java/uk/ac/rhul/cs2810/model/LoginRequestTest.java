package uk.ac.rhul.cs2810.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;



/**
 * Test class for LoginRequest DTO.
 * Verifies constructors, getters, and setters.
 */
public class LoginRequestTest {

    private LoginRequest loginRequest;

    @BeforeEach
    public void setup() {
        // Initialize a default instance before each test
        loginRequest = new LoginRequest();
    }

    @Test
    public void testDefaultConstructor() {
        // Test that the default constructor creates an object with null fields
        assertNull(loginRequest.getUserName(), "Username should be null after default constructor");
        assertNull(loginRequest.getPassword(), "Password should be null after default constructor");
    }

    @Test
    public void testParameterizedConstructor() {
        // Test the constructor with parameters
        String userName = "testuser";
        String password = "testpass";
        LoginRequest parameterizedRequest = new LoginRequest(userName, password);

        assertEquals(userName, parameterizedRequest.getUserName(), "Username should match constructor input");
        assertEquals(password, parameterizedRequest.getPassword(), "Password should match constructor input");
    }

    @Test
    public void testSettersAndGetters() {
        // Test setting and getting username
        String userName = "newuser";
        loginRequest.setUserName(userName);
        assertEquals(userName, loginRequest.getUserName(), "Getter should return the set username");

        // Test setting and getting password
        String password = "newpass";
        loginRequest.setPassword(password);
        assertEquals(password, loginRequest.getPassword(), "Getter should return the set password");
    }

    @Test
    public void testSettersWithNull() {
        // Test setting fields to null
        loginRequest.setUserName(null);
        loginRequest.setPassword(null);

        assertNull(loginRequest.getUserName(), "Username should be null after setting to null");
        assertNull(loginRequest.getPassword(), "Password should be null after setting to null");
    }
}