package uk.ac.rhul.cs2810.controller;

import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.model.PaymentRequest;
import uk.ac.rhul.cs2810.service.PaymentService;

/**
 * Controller class for handling payment-related API end-points.
 */
@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "http://localhost:3000")
@Tag(name = "Payment", description = "Payment Processing API")
public class PaymentController {

  @Autowired
  private PaymentService paymentService;

  /**
   * Processes a payment request using Stripe and returns the transaction details.
   *
   * @param paymentRequest The payment request containing the token, amount, and order ID.
   * @return A ResponseEntity containing the payment result or an error message.
   */
  @PostMapping("/charge")
  @Operation(summary = "Process payment", description = "Process a payment using Stripe")
  @ApiResponse(responseCode = "200", description = "Payment processed successfully")
  @ApiResponse(responseCode = "400", description = "Invalid payment information")
  @ApiResponse(responseCode = "500", description = "Error processing payment")
  public ResponseEntity<?> processPayment(@RequestBody PaymentRequest paymentRequest) {
    try {
      Charge charge = paymentService.processPayment(paymentRequest.getToken(),
          paymentRequest.getAmount(), paymentRequest.getOrderId());

      Map<String, Object> response = new HashMap<>();
      response.put("success", charge.getPaid());
      response.put("chargeId", charge.getId());

      return ResponseEntity.ok(response);
    } catch (StripeException e) {
      Map<String, Object> errorResponse = new HashMap<>();
      errorResponse.put("error", e.getMessage());
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    } catch (Exception e) {
      Map<String, Object> errorResponse = new HashMap<>();
      errorResponse.put("error", "An unexpected error occurred");

      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
  }
}
