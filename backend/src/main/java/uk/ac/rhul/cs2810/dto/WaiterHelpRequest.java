package uk.ac.rhul.cs2810.dto;

/**
 * Data Transfer Object (DTO) for waiter help requests. Used to transfer information about a waiter
 * needing help with a customer.
 *
 * @author Restaurant Management System
 * @version 1.0
 */
public class WaiterHelpRequest {

  /**
   * The table number where help is needed.
   */
  private Integer tableNumber;

  /**
   * The message describing the help needed.
   */
  private String message;

  /**
   * The ID of the order associated with the help request (optional).
   */
  private Long orderId;

  /**
   * The priority of the help request (1-3, with 3 being highest).
   */
  private Integer priority;

  /**
   * Default constructor required for JSON deserialization.
   */
  public WaiterHelpRequest() {}

  /**
   * Constructs a WaiterHelpRequest with specified table number and message.
   *
   * @param tableNumber the table number
   * @param message the message
   */
  public WaiterHelpRequest(Integer tableNumber, String message) {
    this.tableNumber = tableNumber;
    this.message = message;
  }

  /**
   * Constructs a WaiterHelpRequest with specified table number, message, and order ID.
   *
   * @param tableNumber the table number
   * @param message the message
   * @param orderId the order ID
   */
  public WaiterHelpRequest(Integer tableNumber, String message, Long orderId) {
    this.tableNumber = tableNumber;
    this.message = message;
    this.orderId = orderId;
  }

  /**
   * Gets the table number.
   *
   * @return the table number
   */
  public Integer getTableNumber() {
    return tableNumber;
  }

  /**
   * Sets the table number.
   *
   * @param tableNumber the table number to set
   */
  public void setTableNumber(Integer tableNumber) {
    this.tableNumber = tableNumber;
  }

  /**
   * Gets the message.
   *
   * @return the message
   */
  public String getMessage() {
    return message;
  }

  /**
   * Sets the message.
   *
   * @param message the message to set
   */
  public void setMessage(String message) {
    this.message = message;
  }

  /**
   * Gets the order ID.
   *
   * @return the order ID
   */
  public Long getOrderId() {
    return orderId;
  }

  /**
   * Sets the order ID.
   *
   * @param orderId the order ID to set
   */
  public void setOrderId(Long orderId) {
    this.orderId = orderId;
  }

  /**
   * Gets the priority.
   *
   * @return the priority
   */
  public Integer getPriority() {
    return priority;
  }

  /**
   * Sets the priority.
   *
   * @param priority the priority to set
   */
  public void setPriority(Integer priority) {
    this.priority = priority;
  }
}