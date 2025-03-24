package uk.ac.rhul.cs2810.model;

/**
 * Represents a login request with username and password.
 */

public class LoginRequest {
  private String userName;
  private String password;
  private String requestedRole;

  /**
   * Default constructor.
   */
  public LoginRequest() {}

  /**
   * Constructor with username and password.
   *
   * @param userName the username
   * @param password the password
   */
  public LoginRequest(String userName, String password) {
    this.userName = userName;
    this.password = password;
  }

  /**
   * Constructor with username, password, and requested role.
   *
   * @param userName the username
   * @param password the password
   * @param requestedRole the requested role (waiter or kitchen)
   */
  public LoginRequest(String userName, String password, String requestedRole) {
    this.userName = userName;
    this.password = password;
    this.requestedRole = requestedRole;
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

  /**
   * Gets the requested role.
   *
   * @return the requested role
   */
  public String getRequestedRole() {
    return requestedRole != null ? requestedRole : "waiter"; // Default to waiter for backward
  }

  /**
   * Sets the requested role.
   *
   * @param requestedRole the requested role to set
   */
  public void setRequestedRole(String requestedRole) {
    this.requestedRole = requestedRole;
  }
}