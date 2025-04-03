package uk.ac.rhul.cs2810.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.rhul.cs2810.model.Notification;
import uk.ac.rhul.cs2810.model.Notification.NotificationType;
import uk.ac.rhul.cs2810.repository.NotificationRepository;

/**
 * Integration tests for CustomerController. Tests all functionality related to customer operations.
 *
 * @author Restaurant Management System
 * @version 1.0
 */
@SpringBootTest
@AutoConfigureTestDatabase
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@Transactional
public class CustomerControllerTest {

  /** The notification repository. */
  @Autowired
  private NotificationRepository notificationRepository;

  /** The customer controller. */
  @Autowired
  private CustomerController customerController;

  /**
   * Sets up test data before each test. Clears the notification repository.
   */
  @BeforeEach
  void setUp() {
    // Clear repository
    notificationRepository.deleteAll();
  }

  /**
   * Tests calling a waiter. Verifies that the controller creates a notification for the waiter.
   */
  @Test
  void testCallWaiter() {
    // Call waiter for table 5
    ResponseEntity<?> response = customerController.callWaiter(5);

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode(), "Response status should be OK");
    assertTrue(response.getBody() instanceof Map, "Response body should be a Map");
    @SuppressWarnings("unchecked")
    Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
    assertTrue(responseBody.containsKey("message"), "Response should contain a message");
    assertTrue(responseBody.containsKey("success"), "Response should contain a success flag");
    assertTrue((Boolean) responseBody.get("success"), "Success flag should be true");

    // Verify a notification was created
    List<Notification> notifications = notificationRepository.findByTableNumber(5);
    assertEquals(1, notifications.size(), "Should create 1 notification");

    Notification notification = notifications.get(0);
    assertEquals(NotificationType.CUSTOMER_CALL, notification.getType(),
        "Notification type should be CUSTOMER_CALL");
    assertEquals(5, notification.getTableNumber(), "Table number should be 5");
    assertFalse(notification.isRead(), "Notification should be unread");
    assertEquals(3, notification.getPriority(), "Priority should be 3 (highest)");
    assertTrue(notification.getMessage().contains("Customer at table 5"),
        "Message should mention the table number");
  }

  /**
   * Tests calling a waiter with an invalid table number. Verifies that the controller returns a
   * BAD_REQUEST response.
   */
  @Test
  void testCallWaiter_InvalidTableNumber() {
    // Call waiter with invalid table number
    ResponseEntity<?> response = customerController.callWaiter(0);

    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode(),
        "Response status should be BAD_REQUEST");
    assertTrue(response.getBody() instanceof Map, "Response body should be a Map");
    @SuppressWarnings("unchecked")
    Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
    assertTrue(responseBody.containsKey("message"), "Response should contain a message");
    assertTrue(responseBody.get("message").toString().contains("Invalid table number"),
        "Message should indicate invalid table number");

    // Verify no notification was created
    List<Notification> notifications = notificationRepository.findAll();
    assertEquals(0, notifications.size(), "Should not create any notifications");
  }
}