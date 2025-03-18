package uk.ac.rhul.cs2810.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.model.Notification.NotificationType;

/**
 * The {@code NotificationTest} class tests the {@code Notification} class. It checks the expected
 * behavior of the ID, message, type, creation timestamp, read status, order relationship, table
 * number, and priority.
 *
 * @author Restaurant Management System
 * @version 1.1
 */
class NotificationTest {

  /**
   * Tests the default constructor of Notification. Verifies that a new Notification can be created
   * with the default constructor, and that the fields are initialized correctly.
   */
  @Test
  void testDefaultConstructor() {
    Notification notification = new Notification();

    assertNotNull(notification, "Notification should not be null");
    assertNotNull(notification.getCreatedAt(), "Created timestamp should not be null");
    assertFalse(notification.isRead(), "Read status should be false by default");
    assertEquals(1, notification.getPriority(), "Priority should be 1 by default");
  }

  /**
   * Tests the parameterized constructor of Notification with an order. Verifies that a new
   * Notification can be created with the parameterized constructor, and that the fields are set
   * correctly.
   */
  @Test
  void testParameterizedConstructorWithOrder() {
    // Create test objects
    Order order = new Order();
    order.setId(1L);
    order.setTableNumber(5);

    String testMessage = "Test notification message";
    NotificationType testType = NotificationType.ORDER_READY;

    // Create notification with parameterized constructor
    Notification notification = new Notification(testMessage, testType, order);

    // Test values
    assertNotNull(notification, "Notification should not be null");
    assertEquals(testMessage, notification.getMessage(), "Message should match");
    assertEquals(testType, notification.getType(), "Type should match");
    assertEquals(order, notification.getOrder(), "Order should match");
    assertEquals(5, notification.getTableNumber(),
        "Table number should match order's table number");
    assertNotNull(notification.getCreatedAt(), "Created timestamp should not be null");
    assertFalse(notification.isRead(), "Read status should be false by default");
    assertEquals(2, notification.getPriority(), "Priority should be 2 for ORDER_READY");
  }

  /**
   * Tests the parameterized constructor of Notification with a table number. Verifies that a new
   * Notification can be created with the parameterized constructor, and that the fields are set
   * correctly.
   */
  @Test
  void testParameterizedConstructorWithTableNumber() {
    String testMessage = "Test notification message";
    NotificationType testType = NotificationType.CUSTOMER_CALL;
    Integer testTableNumber = 7;

    // Create notification with parameterized constructor
    Notification notification = new Notification(testMessage, testType, testTableNumber);

    // Test values
    assertNotNull(notification, "Notification should not be null");
    assertEquals(testMessage, notification.getMessage(), "Message should match");
    assertEquals(testType, notification.getType(), "Type should match");
    assertEquals(testTableNumber, notification.getTableNumber(), "Table number should match");
    assertNull(notification.getOrder(), "Order should be null");
    assertNotNull(notification.getCreatedAt(), "Created timestamp should not be null");
    assertFalse(notification.isRead(), "Read status should be false by default");
    assertEquals(3, notification.getPriority(), "Priority should be 3 for CUSTOMER_CALL");
  }

  /**
   * Tests the setters and getters of Notification. Verifies that the setters correctly update the
   * fields and the getters return the correct values.
   */
  @Test
  void testSettersAndGetters() {
    Notification notification = new Notification();

    // Set values using setters
    Long testId = 5L;
    notification.setId(testId);

    String testMessage = "Updated notification message";
    notification.setMessage(testMessage);

    NotificationType testType = NotificationType.ORDER_CANCELLED;
    notification.setType(testType);

    String testCreatedAt = LocalDateTime.now().toString();
    notification.setCreatedAt(testCreatedAt);

    notification.setRead(true);

    Order testOrder = new Order();
    testOrder.setId(2L);
    notification.setOrder(testOrder);

    Integer testTableNumber = 8;
    notification.setTableNumber(testTableNumber);

    Integer testPriority = 2;
    notification.setPriority(testPriority);

    // Test values using getters
    assertEquals(testId, notification.getId(), "ID should match");
    assertEquals(testMessage, notification.getMessage(), "Message should match");
    assertEquals(testType, notification.getType(), "Type should match");
    assertEquals(testCreatedAt, notification.getCreatedAt(), "Created timestamp should match");
    assertTrue(notification.isRead(), "Read status should be true");
    assertEquals(testOrder, notification.getOrder(), "Order should match");
    assertEquals(testTableNumber, notification.getTableNumber(), "Table number should match");
    assertEquals(testPriority, notification.getPriority(), "Priority should match");
  }

  /**
   * Tests the read status functionality. Verifies that the read status can be set and retrieved
   * correctly.
   */
  @Test
  void testReadStatus() {
    Notification notification = new Notification();

    // Default value should be false
    assertFalse(notification.isRead(), "Read status should be false by default");

    // Set to true
    notification.setRead(true);
    assertTrue(notification.isRead(), "Read status should be true after setting to true");

    // Set back to false
    notification.setRead(false);
    assertFalse(notification.isRead(), "Read status should be false after setting to false");
  }

  /**
   * Tests the priority based on notification type. Verifies that the priority is set correctly
   * based on the notification type.
   */
  @Test
  void testPriorityByType() {
    // Test CUSTOMER_CALL priority
    Notification customerCall = new Notification("Test", NotificationType.CUSTOMER_CALL, 1);
    assertEquals(3, customerCall.getPriority(), "CUSTOMER_CALL should have priority 3");

    // Test WAITER_HELP priority
    Notification waiterHelp = new Notification("Test", NotificationType.WAITER_HELP, 1);
    assertEquals(2, waiterHelp.getPriority(), "WAITER_HELP should have priority 2");

    // Test ORDER_READY priority
    Notification orderReady = new Notification("Test", NotificationType.ORDER_READY, 1);
    assertEquals(2, orderReady.getPriority(), "ORDER_READY should have priority 2");

    // Test ORDER_CONFIRMED priority
    Notification orderConfirmed = new Notification("Test", NotificationType.ORDER_CONFIRMED, 1);
    assertEquals(1, orderConfirmed.getPriority(), "ORDER_CONFIRMED should have priority 1");

    // Test ORDER_CANCELLED priority
    Notification orderCancelled = new Notification("Test", NotificationType.ORDER_CANCELLED, 1);
    assertEquals(1, orderCancelled.getPriority(), "ORDER_CANCELLED should have priority 1");
  }
}

