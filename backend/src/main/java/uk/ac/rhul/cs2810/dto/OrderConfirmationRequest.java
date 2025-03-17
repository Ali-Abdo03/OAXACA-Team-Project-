package uk.ac.rhul.cs2810.dto;

import java.util.List;

/**
 * Data Transfer Object (DTO) for confirming an order. Used by kitchen staff to confirm the
 * availability of all items in an order.
 *
 * @author Restaurant Management System
 * @version 1.0
 */
public class OrderConfirmationRequest {

  /**
   * The ID of the order to confirm.
   */
  private Long orderId;

  /**
   * List of item availability updates.
   */
  private List<ItemAvailabilityRequest> itemAvailabilities;

  /**
   * Default constructor required for JSON deserialization.
   */
  public OrderConfirmationRequest() {}

  /**
   * Constructs an OrderConfirmationRequest with specified order ID and item availabilities.
   *
   * @param orderId the ID of the order
   * @param itemAvailabilities list of item availability updates
   */
  public OrderConfirmationRequest(Long orderId, List<ItemAvailabilityRequest> itemAvailabilities) {
    this.orderId = orderId;
    this.itemAvailabilities = itemAvailabilities;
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
   * Gets the list of item availability updates.
   *
   * @return the list of item availability updates
   */
  public List<ItemAvailabilityRequest> getItemAvailabilities() {
    return itemAvailabilities;
  }

  /**
   * Sets the list of item availability updates.
   *
   * @param itemAvailabilities the list of item availability updates to set
   */
  public void setItemAvailabilities(List<ItemAvailabilityRequest> itemAvailabilities) {
    this.itemAvailabilities = itemAvailabilities;
  }
}