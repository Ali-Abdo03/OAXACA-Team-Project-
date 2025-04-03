package uk.ac.rhul.cs2810.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the PaymentRequest class.
 */
public class PaymentRequestTest {

  private PaymentRequest paymentRequest;

  @BeforeEach
  public void setUp() {
    paymentRequest = new PaymentRequest();
  }

  @Test
  public void testDefaultConstructor() {
    assertNull(paymentRequest.getOrderId());
    assertNull(paymentRequest.getToken());
    assertEquals(0.0, paymentRequest.getAmount(), 0.001);
  }

  @Test
  public void testOrderIdGetterAndSetter() {
    Long orderId = 123L;
    paymentRequest.setOrderId(orderId);
    assertEquals(orderId, paymentRequest.getOrderId());
  }

  @Test
  public void testTokenGetterAndSetter() {
    String token = "tok_visa_123456";
    paymentRequest.setToken(token);
    assertEquals(token, paymentRequest.getToken());
  }

  @Test
  public void testAmountGetterAndSetter() {
    double amount = 99.99;
    paymentRequest.setAmount(amount);
    assertEquals(amount, paymentRequest.getAmount(), 0.001);
  }

  @Test
  public void testAllArgsConstructor() {
    Long orderId = 456L;
    String token = "tok_amex_789012";
    double amount = 149.95;

    PaymentRequest request = new PaymentRequest(orderId, token, amount);

    assertEquals(orderId, request.getOrderId());
    assertEquals(token, request.getToken());
    assertEquals(amount, request.getAmount(), 0.001);
  }

  @Test
  public void testEqualsAndHashCode() {
    PaymentRequest request1 = new PaymentRequest(1L, "tok_1", 10.0);
    PaymentRequest request2 = new PaymentRequest(1L, "tok_1", 10.0);
    PaymentRequest request3 = new PaymentRequest(2L, "tok_2", 20.0);

    // Test equals
    assertEquals(request1, request2);
    assertNotEquals(request1, request3);

    // Test hashCode
    assertEquals(request1.hashCode(), request2.hashCode());
    assertNotEquals(request1.hashCode(), request3.hashCode());
  }

  @Test
  public void testToString() {
    PaymentRequest request = new PaymentRequest(789L, "tok_visa_456", 299.95);
    String toString = request.toString();

    assertTrue(toString.contains("789"));
    assertTrue(toString.contains("tok_visa_456"));
    assertTrue(toString.contains("299.95"));
  }
}
