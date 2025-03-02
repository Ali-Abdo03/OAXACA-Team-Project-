package uk.ac.rhul.cs2810.model;

import java.util.Objects;

public class PaymentRequest {
  private Long orderId;
  private String token;
  private double amount;

  // Default constructor
  public PaymentRequest() {}

  // All-args constructor
  public PaymentRequest(Long orderId, String token, double amount) {
    this.orderId = orderId;
    this.token = token;
    this.amount = amount;
  }

  // Getters and setters
  public Long getOrderId() {
    return orderId;
  }

  public void setOrderId(Long orderId) {
    this.orderId = orderId;
  }

  public String getToken() {
    return token;
  }

  public void setToken(String token) {
    this.token = token;
  }

  public double getAmount() {
    return amount;
  }

  public void setAmount(double amount) {
    this.amount = amount;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o)
      return true;
    if (o == null || getClass() != o.getClass())
      return false;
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
