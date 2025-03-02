package uk.ac.rhul.cs2810.model;

import java.util.Objects;

/**
 * Represents a payment request sent to the payment processing service. Contains information about
 * the order to be paid for and payment details.
 */
public class PaymentRequest {
  private Long orderId;
  private String token;
  private double amount;

  /**
   * Default constructor for PaymentRequest.
   */
  public PaymentRequest() {}

  /**
   * Constructs a PaymentRequest with all required fields.
   *
   * @param orderId the ID of the order being paid for
   * @param token the payment token from the payment provider
   * @param amount the payment amount
   */
  public PaymentRequest(Long orderId, String token, double amount) {
    this.orderId = orderId;
    this.token = token;
    this.amount = amount;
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
   * Gets the payment token.
   *
   * @return the payment token
   */
  public String getToken() {
    return token;
  }

  /**
   * Sets the payment token.
   *
   * @param token the payment token to set
   */
  public void setToken(String token) {
    this.token = token;
  }

  /**
   * Gets the payment amount.
   *
   * @return the payment amount
   */
  public double getAmount() {
    return amount;
  }

  /**
   * Sets the payment amount.
   *
   * @param amount the payment amount to set
   */
  public void setAmount(double amount) {
    this.amount = amount;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    PaymentRequest that = (PaymentRequest) o;
    return Double.compare(that.amount, amount) == 0 && Objects.equals(orderId, that.orderId)
        && Objects.equals(token, that.token);
  }

  @Override
  public int hashCode() {
    return Objects.hash(orderId, token, amount);
  }

  @Override
  public String toString() {
    return "PaymentRequest{" + "orderId=" + orderId + ", token='" + token + '\'' + ", amount="
        + amount + '}';
  }
}
