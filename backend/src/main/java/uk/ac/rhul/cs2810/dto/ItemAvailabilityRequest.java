package uk.ac.rhul.cs2810.dto;

/**
 * Data Transfer Object (DTO) for updating the availability of an order item. Used by kitchen staff
 * to confirm whether an item is available.
 *
 * @author Restaurant Management System
 * @version 1.0
 */
public class ItemAvailabilityRequest {

  /**
   * The ID of the order item.
   */
  private Long orderItemId;

  /**
   * Flag indicating whether the item is available.
   */
  private boolean available;

  /**
   * Default constructor required for JSON deserialization.
   */
  public ItemAvailabilityRequest() {}

  /**
   * Constructs an ItemAvailabilityRequest with specified order item ID and availability.
   *
   * @param orderItemId the ID of the order item
   * @param available true if the item is available, false otherwise
   */
  public ItemAvailabilityRequest(Long orderItemId, boolean available) {
    this.orderItemId = orderItemId;
    this.available = available;
  }

  /**
   * Gets the order item ID.
   *
   * @return the order item ID
   */
  public Long getOrderItemId() {
    return orderItemId;
  }

  /**
   * Sets the order item ID.
   *
   * @param orderItemId the order item ID to set
   */
  public void setOrderItemId(Long orderItemId) {
    this.orderItemId = orderItemId;
  }

  /**
   * Checks if the item is available.
   *
   * @return true if the item is available, false otherwise
   */
  public boolean isAvailable() {
    return available;
  }

  /**
   * Sets whether the item is available.
   *
   * @param available true if the item is available, false otherwise
   */
  public void setAvailable(boolean available) {
    this.available = available;
  }
}

