package uk.ac.rhul.cs2810.model;

/**
 * Data Transfer Object for login requests.
 * Used to capture login credentials from frontend requests.
 */
public class LoginRequest {
    private String userName;
    private String password;
    
    // Default constructor for JSON deserialization
    public LoginRequest() {}
    
    /**
     * Constructor with all fields.
     * 
     * @param userName the username
     * @param password the password
     */
    public LoginRequest(String userName, String password) {
        this.userName = userName;
        this.password = password;
    }
    
    /**
     * Gets the username.
     * 
     * @return the username
     */
    public String getUserName() {
        return userName;
    }
    
    /**
     * Sets the username.
     * 
     * @param userName the username to set
     */
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    /**
     * Gets the password.
     * 
     * @return the password
     */
    public String getPassword() {
        return password;
    }
    
    /**
     * Sets the password.
     * 
     * @param password the password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }
}