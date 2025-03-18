package uk.ac.rhul.cs2810.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
import uk.ac.rhul.cs2810.dto.WaiterHelpRequest;
import uk.ac.rhul.cs2810.model.Notification;
import uk.ac.rhul.cs2810.model.Notification.NotificationType;
import uk.ac.rhul.cs2810.model.Order;
import uk.ac.rhul.cs2810.model.Order.OrderStatus;
import uk.ac.rhul.cs2810.repository.NotificationRepository;
import uk.ac.rhul.cs2810.repository.OrderRepository;

/**
 * Integration tests for NotificationController. Uses a real database for testing instead of mocking
 * dependencies.
 */
@SpringBootTest
@AutoConfigureTestDatabase
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@Transactional // Add this to keep the Hibernate session open during test methods
class NotificationControllerTest {

  @Autowired
  private NotificationRepository notificationRepository;

  @Autowired
  private OrderRepository orderRepository;

  @Autowired
  private NotificationController notificationController;

  private Notification testNotification;
  private Order testOrder;

  @BeforeEach
  void setUp() {
    // Clear repositories
    notificationRepository.deleteAll();
    orderRepository.deleteAll();

    // Create and save a test order
    testOrder = new Order();
    testOrder.setOrderDate("2025-03-18"); // Using current date for realism
    testOrder.setTableNumber(5);
    testOrder.setStatus(OrderStatus.PENDING);
    testOrder.setTotalPrice(15.99);
    testOrder = orderRepository.save(testOrder);

    // Create and save a test notification
    testNotification = new Notification("Test notification message", NotificationType.WAITER_HELP,
        testOrder.getTableNumber());
    testNotification.setOrder(testOrder);
    testNotification.setPriority(1);
    testNotification = notificationRepository.save(testNotification);

    // Verify the notification was saved correctly
    assertNotNull(testNotification.getId());
  }

  @Test
  void testGetAllNotifications() {
    // Get all notifications
    List<Notification> notifications = notificationController.getAllNotifications();

    // Verify the notification list contains our test notification
    assertEquals(1, notifications.size());
    assertEquals(testNotification.getId(), notifications.get(0).getId());
  }

  @Test
  void testGetUnreadNotifications() {
    // Get unread notifications
    List<Notification> unreadNotifications = notificationController.getUnreadNotifications();

    // Verify the unread notification list contains our test notification (initially unread)
    assertEquals(1, unreadNotifications.size());
    assertEquals(testNotification.getId(), unreadNotifications.get(0).getId());
    assertTrue(unreadNotifications.get(0).isRead() == false);
  }

  @Test
  void testGetNotificationsByType_Success() {
    // Get notifications by type
    ResponseEntity<?> response = notificationController.getNotificationsByType("WAITER_HELP");

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertTrue(response.getBody() instanceof List);
    @SuppressWarnings("unchecked")
    List<Notification> notifications = (List<Notification>) response.getBody();

    // Verify the notifications
    assertEquals(1, notifications.size());
    assertEquals(testNotification.getId(), notifications.get(0).getId());
  }

  @Test
  void testGetNotificationsByType_InvalidType() {
    // Get notifications by invalid type
    ResponseEntity<?> response = notificationController.getNotificationsByType("INVALID_TYPE");

    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertTrue(response.getBody() instanceof Map);
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Invalid notification type"));
  }

  @Test
  void testGetUnreadNotificationsByType_Success() {
    // Get unread notifications by type
    ResponseEntity<?> response = notificationController.getUnreadNotificationsByType("WAITER_HELP");

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertTrue(response.getBody() instanceof List);
    @SuppressWarnings("unchecked")
    List<Notification> notifications = (List<Notification>) response.getBody();

    // Verify the notifications
    assertEquals(1, notifications.size());
    assertEquals(testNotification.getId(), notifications.get(0).getId());
    assertTrue(notifications.get(0).isRead() == false);
  }

  @Test
  void testGetUnreadNotificationsByType_InvalidType() {
    // Get unread notifications by invalid type
    ResponseEntity<?> response =
        notificationController.getUnreadNotificationsByType("INVALID_TYPE");

    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertTrue(response.getBody() instanceof Map);
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Invalid notification type"));
  }

  @Test
  void testGetNotificationsByTable() {
    // Get notifications by table
    List<Notification> notifications =
        notificationController.getNotificationsByTable(testOrder.getTableNumber());

    // Verify the notification list contains our test notification
    assertEquals(1, notifications.size());
    assertEquals(testNotification.getId(), notifications.get(0).getId());
  }

  @Test
  void testGetUnreadNotificationsByTable() {
    // Get unread notifications by table
    List<Notification> unreadNotifications =
        notificationController.getUnreadNotificationsByTable(testOrder.getTableNumber());

    // Verify the unread notification list contains our test notification
    assertEquals(1, unreadNotifications.size());
    assertEquals(testNotification.getId(), unreadNotifications.get(0).getId());
    assertTrue(unreadNotifications.get(0).isRead() == false);
  }

  @Test
  void testCreateWaiterHelpNotification_Success() {
    // Create a new waiter help notification
    WaiterHelpRequest request = new WaiterHelpRequest();
    request.setTableNumber(6);
    request.setMessage("Need help at table 6");
    request.setOrderId(null); // No order for this test
    request.setPriority(2);

    // Create the notification using controller
    ResponseEntity<?> response = notificationController.createWaiterHelpNotification(request);

    // Verify the response
    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    Notification savedNotification = (Notification) response.getBody();

    // Verify the notification was saved
    assertNotNull(savedNotification);
    assertNotNull(savedNotification.getId());
    assertEquals("Need help at table 6", savedNotification.getMessage());
    assertEquals(NotificationType.WAITER_HELP, savedNotification.getType());
    assertEquals(6, savedNotification.getTableNumber());
    assertEquals(2, savedNotification.getPriority());
    assertTrue(savedNotification.isRead() == false);
    }

  @Test
  void testCreateWaiterHelpNotification_MissingTableNumber() {
    // Create a waiter help notification with missing table number
    WaiterHelpRequest request = new WaiterHelpRequest();
    request.setMessage("Need help");
    request.setOrderId(null);
    request.setPriority(1);

    // Create the notification using controller
    ResponseEntity<?> response = notificationController.createWaiterHelpNotification(request);

    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertTrue(response.getBody() instanceof Map);
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Table number is required"));
  }

  @Test
  void testCreateCustomerCallNotification_Success() {
    // Create a customer call notification
    ResponseEntity<?> response = notificationController.createCustomerCallNotification(7);

    // Verify the response
    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    Notification savedNotification = (Notification) response.getBody();

    // Verify the notification was saved
    assertNotNull(savedNotification);
    assertNotNull(savedNotification.getId());
    assertEquals("Customer at table 7 is calling for assistance", savedNotification.getMessage());
    assertEquals(NotificationType.CUSTOMER_CALL, savedNotification.getType());
    assertEquals(7, savedNotification.getTableNumber());
    assertTrue(savedNotification.isRead() == false);
  }

  @Test
  void testMarkNotificationAsRead_Success() {
    // Mark notification as read
    ResponseEntity<?> response =
        notificationController.markNotificationAsRead(testNotification.getId());

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode());
    Notification updatedNotification = (Notification) response.getBody();
    assertTrue(updatedNotification.isRead());
  }

  @Test
  void testMarkNotificationAsRead_NotFound() {
    // Mark non-existent notification as read
    ResponseEntity<?> response = notificationController.markNotificationAsRead(999L);

    // Verify the response
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertTrue(response.getBody() instanceof Map);
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Notification not found"));
  }

  @Test
  void testMarkAllNotificationsAsRead_Success() {
    // Create another notification to test bulk update
    Notification anotherNotification =
        new Notification("Another test message", NotificationType.CUSTOMER_CALL, 6);
    notificationRepository.save(anotherNotification);

    // Mark all notifications as read
    ResponseEntity<?> response = notificationController.markAllNotificationsAsRead();

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertTrue(response.getBody() instanceof Map);
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("All notifications marked as read"));

    // Verify all notifications are marked as read
    List<Notification> allNotifications = notificationRepository.findAll();
    assertEquals(2, allNotifications.size());
    for (Notification notification : allNotifications) {
      assertTrue(notification.isRead());
    }
  }

  @Test
  void testDeleteNotification_Success() {
    // Delete notification
    ResponseEntity<?> response =
        notificationController.deleteNotification(testNotification.getId());

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertTrue(response.getBody() instanceof Map);
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Notification deleted successfully"));

    // Verify the notification is deleted
    assertTrue(!notificationRepository.existsById(testNotification.getId()));
  }

  @Test
  void testDeleteNotification_NotFound() {
    // Delete non-existent notification
    ResponseEntity<?> response = notificationController.deleteNotification(999L);

    // Verify the response
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertTrue(response.getBody() instanceof Map);
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Notification not found"));
  }
}