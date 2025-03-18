package uk.ac.rhul.cs2810.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.rhul.cs2810.model.MenuItem;
import uk.ac.rhul.cs2810.model.MenuItem.Category;
import uk.ac.rhul.cs2810.model.Notification;
import uk.ac.rhul.cs2810.model.Notification.NotificationType;
import uk.ac.rhul.cs2810.model.Order;
import uk.ac.rhul.cs2810.model.Order.OrderStatus;
import uk.ac.rhul.cs2810.repository.MenuItemRepository;
import uk.ac.rhul.cs2810.repository.NotificationRepository;
import uk.ac.rhul.cs2810.repository.OrderRepository;

/**
 * Integration tests for NotificationController. Tests all functionality related to notification
 * management.
 *
 * @author Restaurant Management System
 * @version 1.0
 */
@SpringBootTest
@AutoConfigureTestDatabase
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@Transactional
public class NotificationControllerTest {

  /** The notification repository. */
  @Autowired
  private NotificationRepository notificationRepository;

  /** The order repository. */
  @Autowired
  private OrderRepository orderRepository;

  /** The menu item repository. */
  @Autowired
  private MenuItemRepository menuItemRepository;

  /** The notification controller. */
  @Autowired
  private NotificationController notificationController;

  /** Test order. */
  private Order testOrder;

  /** Test notifications. */
  private Notification readyNotification;
  private Notification confirmedNotification;
  private Notification cancelledNotification;

  /**
   * Sets up test data before each test. Creates orders and notifications.
   */
  @BeforeEach
  void setUp() {
    // Clear repositories
    notificationRepository.deleteAll();
    orderRepository.deleteAll();
    menuItemRepository.deleteAll();

    // Create a menu item
    MenuItem menuItem = new MenuItem();
    menuItem.setName("Test Item");
    menuItem.setPrice(10.99);
    menuItem.setCategory(Category.Mains);
    menuItem.setDescription("Test Description");
    menuItem = menuItemRepository.save(menuItem);

    // Create an order
    testOrder = new Order();
    testOrder.setOrderDate(LocalDateTime.now().toString());
    testOrder.setTableNumber(5);
    testOrder.setStatus(OrderStatus.READY);
    testOrder = orderRepository.save(testOrder);

    // Create notifications
    readyNotification = new Notification("Order #" + testOrder.getId() + " is ready to be served.",
        NotificationType.ORDER_READY, testOrder);
    readyNotification = notificationRepository.save(readyNotification);

    confirmedNotification =
        new Notification("Order #" + testOrder.getId() + " has been confirmed by kitchen staff.",
            NotificationType.ORDER_CONFIRMED, testOrder);
    confirmedNotification.setRead(true); // Mark as read
    confirmedNotification = notificationRepository.save(confirmedNotification);

    cancelledNotification = new Notification("Order #" + testOrder.getId() + " has been cancelled.",
        NotificationType.ORDER_CANCELLED, testOrder);
    cancelledNotification = notificationRepository.save(cancelledNotification);
  }

  /**
   * Tests getting all notifications. Verifies that the controller returns all notifications.
   */
  @Test
  void testGetAllNotifications() {
    // Get all notifications
    List<Notification> notifications = notificationController.getAllNotifications();

    // Verify the response
    assertNotNull(notifications, "Notifications should not be null");
    assertEquals(3, notifications.size(), "Should return 3 notifications");
  }

  /**
   * Tests getting unread notifications. Verifies that the controller returns only unread
   * notifications.
   */
  @Test
  void testGetUnreadNotifications() {
    // Get unread notifications
    List<Notification> unreadNotifications = notificationController.getUnreadNotifications();

    // Verify the response
    assertNotNull(unreadNotifications, "Unread notifications should not be null");
    assertEquals(2, unreadNotifications.size(), "Should return 2 unread notifications");

    // Verify that all returned notifications are unread
    for (Notification notification : unreadNotifications) {
      assertFalse(notification.isRead(), "Notification should be unread");
    }
  }

  /**
   * Tests getting notifications by type. Verifies that the controller returns notifications of the
   * specified type.
   */
  @Test
  void testGetNotificationsByType() {
    // Get notifications by type
    ResponseEntity<?> response = notificationController.getNotificationsByType("ORDER_READY");

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode(), "Response status should be OK");
    assertTrue(response.getBody() instanceof List, "Response body should be a List");
    @SuppressWarnings("unchecked")
    List<Notification> notifications = (List<Notification>) response.getBody();
    assertEquals(1, notifications.size(), "Should return 1 notification of type ORDER_READY");
    assertEquals(NotificationType.ORDER_READY, notifications.get(0).getType(),
        "Notification type should be ORDER_READY");
  }

  /**
   * Tests getting notifications by an invalid type. Verifies that the controller returns a
   * BAD_REQUEST response.
   */
  @Test
  void testGetNotificationsByType_InvalidType() {
    // Get notifications by invalid type
    ResponseEntity<?> response = notificationController.getNotificationsByType("INVALID_TYPE");

    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode(),
        "Response status should be BAD_REQUEST");
    assertTrue(response.getBody() instanceof Map, "Response body should be a Map");
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"), "Response should contain a message");
    assertTrue(responseBody.get("message").contains("Invalid notification type"),
        "Message should indicate invalid type");
  }

  /**
   * Tests getting unread notifications by type. Verifies that the controller returns unread
   * notifications of the specified type.
   */
  @Test
  void testGetUnreadNotificationsByType() {
    // Get unread notifications by type
    ResponseEntity<?> response = notificationController.getUnreadNotificationsByType("ORDER_READY");

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode(), "Response status should be OK");
    assertTrue(response.getBody() instanceof List, "Response body should be a List");
    @SuppressWarnings("unchecked")
    List<Notification> notifications = (List<Notification>) response.getBody();
    assertEquals(1, notifications.size(),
        "Should return 1 unread notification of type ORDER_READY");
    assertEquals(NotificationType.ORDER_READY, notifications.get(0).getType(),
        "Notification type should be ORDER_READY");
    assertFalse(notifications.get(0).isRead(), "Notification should be unread");
  }

  /**
   * Tests marking a notification as read. Verifies that the controller correctly updates the read
   * status.
   */
  @Test
  void testMarkNotificationAsRead() {
    // Mark notification as read
    ResponseEntity<?> response =
        notificationController.markNotificationAsRead(readyNotification.getId());

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode(), "Response status should be OK");
    Notification updatedNotification = (Notification) response.getBody();
    assertNotNull(updatedNotification, "Updated notification should not be null");
    assertTrue(updatedNotification.isRead(), "Notification should be marked as read");

    // Verify the notification was updated in the database
    Optional<Notification> dbNotification =
        notificationRepository.findById(readyNotification.getId());
    assertTrue(dbNotification.isPresent(), "Notification should exist in the database");
    assertTrue(dbNotification.get().isRead(),
        "Notification should be marked as read in the database");
  }

  /**
   * Tests marking a non-existent notification as read. Verifies that the controller returns a
   * NOT_FOUND response.
   */
  @Test
  void testMarkNotificationAsRead_NotFound() {
    // Mark non-existent notification as read
    ResponseEntity<?> response = notificationController.markNotificationAsRead(999L);

    // Verify the response
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode(),
        "Response status should be NOT_FOUND");
    assertTrue(response.getBody() instanceof Map, "Response body should be a Map");
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"), "Response should contain a message");
    assertTrue(responseBody.get("message").contains("Notification not found"),
        "Message should indicate notification not found");
  }

  /**
   * Tests marking all notifications as read. Verifies that the controller correctly updates the
   * read status of all notifications.
   */
  @Test
  void testMarkAllNotificationsAsRead() {
    // Mark all notifications as read
    ResponseEntity<?> response = notificationController.markAllNotificationsAsRead();

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode(), "Response status should be OK");
    assertTrue(response.getBody() instanceof Map, "Response body should be a Map");
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"), "Response should contain a message");
    assertTrue(responseBody.get("message").contains("All notifications marked as read"),
        "Message should indicate all notifications marked as read");

    // Verify all notifications are marked as read in the database
    List<Notification> unreadNotifications = notificationRepository.findByReadFalse();
    assertEquals(0, unreadNotifications.size(), "Should be no unread notifications");
  }

  /**
   * Tests deleting a notification. Verifies that the controller correctly deletes the notification.
   */
  @Test
  void testDeleteNotification() {
    // Delete notification
    ResponseEntity<?> response =
        notificationController.deleteNotification(readyNotification.getId());

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode(), "Response status should be OK");
    assertTrue(response.getBody() instanceof Map, "Response body should be a Map");
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"), "Response should contain a message");
    assertTrue(responseBody.get("message").contains("Notification deleted successfully"),
        "Message should indicate notification deleted successfully");

    // Verify the notification was deleted from the database
    Optional<Notification> dbNotification =
        notificationRepository.findById(readyNotification.getId());
    assertFalse(dbNotification.isPresent(), "Notification should not exist in the database");
  }

  /**
   * Tests deleting a non-existent notification. Verifies that the controller returns a NOT_FOUND
   * response.
   */
  @Test
  void testDeleteNotification_NotFound() {
    // Delete non-existent notification
    ResponseEntity<?> response = notificationController.deleteNotification(999L);

    // Verify the response
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode(),
        "Response status should be NOT_FOUND");
    assertTrue(response.getBody() instanceof Map, "Response body should be a Map");
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"), "Response should contain a message");
    assertTrue(responseBody.get("message").contains("Notification not found"),
        "Message should indicate notification not found");
  }
}