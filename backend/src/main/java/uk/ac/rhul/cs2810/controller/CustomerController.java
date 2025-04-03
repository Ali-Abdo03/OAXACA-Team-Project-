package uk.ac.rhul.cs2810.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.model.Notification;
import uk.ac.rhul.cs2810.model.Notification.NotificationType;
import uk.ac.rhul.cs2810.repository.NotificationRepository;

/**
 * REST controller for customer operations. Provides endpoints for customer interactions like
 * calling a waiter.
 *
 * @author Restaurant Management System
 * @version 1.0
 */
@RestController
@RequestMapping("/customer")
@CrossOrigin(origins = "http://localhost:3000")
@Tag(name = "Customer", description = "Customer Operations API")
public class CustomerController {

  @Autowired
  private NotificationRepository notificationRepository;

  /**
   * Handles a customer's request for waiter assistance. Creates a notification for waiters to
   * respond to.
   *
   * @param tableNumber the table number requesting assistance
   * @return a success response or an error response
   */
  @PostMapping("/call-waiter/{tableNumber}")
  @Operation(summary = "Call waiter",
      description = "Creates a notification for a customer calling for a waiter")
  @ApiResponse(responseCode = "200", description = "Successfully created call notification")
  @ApiResponse(responseCode = "400", description = "Invalid table number")
  public ResponseEntity<?> callWaiter(
      @Parameter(description = "Table number") @PathVariable Integer tableNumber) {
    try {
      if (tableNumber == null || tableNumber <= 0) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Map.of("message", "Invalid table number"));
      }

      // Create notification
      Notification notification =
          new Notification("Customer at table " + tableNumber + " is calling for assistance",
              NotificationType.CUSTOMER_CALL, tableNumber);

      // Set high priority for customer calls
      notification.setPriority(3);

      notificationRepository.save(notification);

      return ResponseEntity.ok(Map.of("message",
          "Waiter has been notified. Someone will assist you shortly.", "success", true));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
          Map.of("message", "Failed to process your request. Please try again.", "success", false));
    }
  }
}