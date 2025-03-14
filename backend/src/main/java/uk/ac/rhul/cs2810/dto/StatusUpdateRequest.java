package uk.ac.rhul.cs2810.dto;

/**
 * Data Transfer Object (DTO) for order status updates. Used to transfer status update information
 * from the client to the server.
 *
 * @author Restaurant Management System
 * @version 1.0
 */

public class StatusUpdateRequest {
  /**
   * The new status for the order.
   */
  private String status;

  /**
   * Default constructor required for JSON deserialization.
   */
  public StatusUpdateRequest() {}

  /**
   * Constructs a StatusUpdateRequest with a specified status.
   *
   * @param status the new status for the order
   */
  public StatusUpdateRequest(String status) {
    this.status = status;
  }

  /**
   * Gets the status.
   *
   * @return the status
   */
  public String getStatus() {
    return status;
  }

  /**
   * Sets the status.
   *
   * @param status the status to set
   */
  public void setStatus(String status) {
    this.status = status;
  }
}