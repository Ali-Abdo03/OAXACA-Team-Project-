package uk.ac.rhul.cs2810.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.stripe.exception.CardException;
import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import uk.ac.rhul.cs2810.model.PaymentRequest;
import uk.ac.rhul.cs2810.service.PaymentService;

@ExtendWith(MockitoExtension.class)
class PaymentControllerTest {

  @Mock
  private PaymentService paymentService;

  @InjectMocks
  private PaymentController paymentController;

  private PaymentRequest paymentRequest;

  @BeforeEach
  void setUp() {
    // Setup default payment request
    paymentRequest = new PaymentRequest();
    paymentRequest.setToken("tok_visa");
    paymentRequest.setAmount(1000L); // $10.00
    paymentRequest.setOrderId(123L);
  }

  @Test
  void testProcessPayment_Success() throws StripeException {
    // Create a real Charge mock with the necessary behavior
    Charge mockCharge = mock(Charge.class);
    when(mockCharge.getPaid()).thenReturn(true);
    when(mockCharge.getId()).thenReturn("ch_123456");

    // Make sure the service returns our properly configured mock
    doReturn(mockCharge).when(paymentService).processPayment(eq(paymentRequest.getToken()),
        eq(paymentRequest.getAmount()), eq(paymentRequest.getOrderId()));

    // Execute method
    ResponseEntity<?> response = paymentController.processPayment(paymentRequest);

    // Verify response
    assertEquals(HttpStatus.OK, response.getStatusCode(),
        "Expected 200 OK status but got: " + response.getStatusCode());
    assertNotNull(response.getBody(), "Response body should not be null");

    @SuppressWarnings("unchecked")
    Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
    assertTrue((Boolean) responseBody.get("success"), "Response should indicate payment success");
    assertEquals("ch_123456", responseBody.get("chargeId"),
        "Response should include the correct charge ID");

    // Verify service was called with correct parameters
    verify(paymentService).processPayment(paymentRequest.getToken(), paymentRequest.getAmount(),
        paymentRequest.getOrderId());
  }

  @Test
  void testProcessPayment_StripeException() throws StripeException {
    // Use CardException which is a concrete subclass of StripeException
    CardException cardException = new CardException("Invalid card", // Error message
        "invalid_card", // Error code
        null, // Parameter
        null, // Charge ID
        null, // Decline code
        null, // Payment Intent ID
        null, // Setup Intent ID
        null);

    // Configure service to throw the exception with exact parameters
    doThrow(cardException).when(paymentService).processPayment(eq(paymentRequest.getToken()),
        eq(paymentRequest.getAmount()), eq(paymentRequest.getOrderId()));

    // Execute method
    ResponseEntity<?> response = paymentController.processPayment(paymentRequest);

    // Verify response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode(),
        "Expected 400 BAD_REQUEST status but got: " + response.getStatusCode());
    assertNotNull(response.getBody(), "Response body should not be null");

    @SuppressWarnings("unchecked")
    Map<String, Object> responseBody = (Map<String, Object>) response.getBody();

    // Use assertThat with contains instead of assertEquals for flexible error message matching
    String errorMessage = (String) responseBody.get("error");
    assertTrue(errorMessage.contains("Invalid card"),
        "Error message should contain 'Invalid card' but was: " + errorMessage);
  }

  @Test
  void testProcessPayment_UnexpectedException() throws StripeException {
    // Configure mock to throw RuntimeException with exact parameters
    doThrow(new RuntimeException("Database connection failed")).when(paymentService).processPayment(
        eq(paymentRequest.getToken()), eq(paymentRequest.getAmount()),
        eq(paymentRequest.getOrderId()));

    // Execute method
    ResponseEntity<?> response = paymentController.processPayment(paymentRequest);

    // Verify response
    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    assertNotNull(response.getBody());

    @SuppressWarnings("unchecked")
    Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
    assertEquals("An unexpected error occurred", responseBody.get("error"));
  }

  @Test
  void testProcessPayment_NullPaymentRequest() {
    // Execute method with null request
    ResponseEntity<?> response = paymentController.processPayment(null);

    // Verify response
    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

    @SuppressWarnings("unchecked")
    Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
    assertEquals("An unexpected error occurred", responseBody.get("error"));
  }
}
