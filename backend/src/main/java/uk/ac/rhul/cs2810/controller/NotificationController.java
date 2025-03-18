package uk.ac.rhul.cs2810.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.dto.WaiterHelpRequest;
import uk.ac.rhul.cs2810.model.Notification;
import uk.ac.rhul.cs2810.model.Notification.NotificationType;
import uk.ac.rhul.cs2810.model.Order;
import uk.ac.rhul.cs2810.repository.NotificationRepository;
import uk.ac.rhul.cs2810.repository.OrderRepository;

/**
 * REST controller for managing notifications. Provides endpoints for creating, retrieving, and
 * updating notifications.
 *
 * @author Restaurant Management System
 * @version 1.1
 */
@RestController
@RequestMapping("/notifications")
@CrossOrigin(origins = "http://localhost:3000")
@Tag(name = "Notifications", description = "Notification Management API")
public class NotificationController {

  @Autowired
  private NotificationRepository notificationRepository;

  @Autowired
  private OrderRepository orderRepository;

  /**
   * Retrieves all notifications.
   *
   * @return a list of all notifications
   */
  @GetMapping
  @Operation(summary = "Get all notifications",
      description = "Retrieves all notifications from the database")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved all notifications")
  public List<Notification> getAllNotifications() {
    return notificationRepository.findAllByOrderByPriorityDescCreatedAtDesc();
  }

  /**
   * Retrieves all unread notifications.
   *
   * @return a list of all unread notifications
   */
  @GetMapping("/unread")
  @Operation(summary = "Get unread notifications",
      description = "Retrieves all unread notifications")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved unread notifications")
  public List<Notification> getUnreadNotifications() {
    return notificationRepository.findByReadOrderByPriorityDescCreatedAtDesc(false);
  }

  /**
   * Retrieves all notifications of a specific type.
   *
   * @param type the notification type
   * @return a list of notifications of the specified type
   */
  @GetMapping("/type/{type}")
  @Operation(summary = "Get notifications by type",
      description = "Retrieves all notifications of a specific type")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved notifications")
  @ApiResponse(responseCode = "400", description = "Invalid notification type")
  public ResponseEntity<?> getNotificationsByType(
      @Parameter(description = "Notification type") @PathVariable String type) {
    try {
      NotificationType notificationType = NotificationType.valueOf(type.toUpperCase());
      List<Notification> notifications = notificationRepository.findByType(notificationType);
      return ResponseEntity.ok(notifications);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(Map.of("message", "Invalid notification type: " + type));
    }
  }

  /**
   * Retrieves all unread notifications of a specific type.
   *
   * @param type the notification type
   * @return a list of unread notifications of the specified type
   */
  @GetMapping("/type/{type}/unread")
  @Operation(summary = "Get unread notifications by type",
      description = "Retrieves all unread notifications of a specific type")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved notifications")
  @ApiResponse(responseCode = "400", description = "Invalid notification type")
  public ResponseEntity<?> getUnreadNotificationsByType(
      @Parameter(description = "Notification type") @PathVariable String type) {
    try {
      NotificationType notificationType = NotificationType.valueOf(type.toUpperCase());
      List<Notification> notifications =
          notificationRepository.findByTypeAndRead(notificationType, false);
      return ResponseEntity.ok(notifications);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(Map.of("message", "Invalid notification type: " + type));
    }
  }

  /**
   * Retrieves all notifications for a specific table.
   *
   * @param tableNumber the table number
   * @return a list of notifications for the specified table
   */
  @GetMapping("/table/{tableNumber}")
  @Operation(summary = "Get notifications by table",
      description = "Retrieves all notifications for a specific table")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved notifications")
  public List<Notification> getNotificationsByTable(
      @Parameter(description = "Table number") @PathVariable Integer tableNumber) {
    return notificationRepository.findByTableNumber(tableNumber);
  }

  /**
   * Retrieves all unread notifications for a specific table.
   *
   * @param tableNumber the table number
   * @return a list of unread notifications for the specified table
   */
  @GetMapping("/table/{tableNumber}/unread")
  @Operation(summary = "Get unread notifications by table",
      description = "Retrieves all unread notifications for a specific table")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved notifications")
  public List<Notification> getUnreadNotificationsByTable(
      @Parameter(description = "Table number") @PathVariable Integer tableNumber) {
    return notificationRepository.findByTableNumberAndRead(tableNumber, false);
  }

  /**
   * Creates a notification for a waiter needing help with a customer.
   *
   * @param request the waiter help request
   * @return the created notification or an error response
   */
  @PostMapping("/waiter-help")
  @Operation(summary = "Create waiter help notification",
      description = "Creates a notification for a waiter needing help with a customer")
  @ApiResponse(responseCode = "201", description = "Successfully created notification")
  @ApiResponse(responseCode = "400", description = "Invalid request")
  public ResponseEntity<?> createWaiterHelpNotification(@RequestBody WaiterHelpRequest request) {
    try {
      if (request.getTableNumber() == null) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Map.of("message", "Table number is required"));
      }

      String message = request.getMessage();
      if (message == null || message.trim().isEmpty()) {
        message = "Waiter needs assistance with table " + request.getTableNumber();
      }

      // Create notification
      Notification notification =
          new Notification(message, NotificationType.WAITER_HELP, request.getTableNumber());

      // Set priority if provided
      if (request.getPriority() != null) {
        notification.setPriority(request.getPriority());
      }

      // Set order if provided
      if (request.getOrderId() != null) {
        Optional<Order> orderOpt = orderRepository.findById(request.getOrderId());
        orderOpt.ifPresent(notification::setOrder);
      }

      Notification savedNotification = notificationRepository.save(notification);
      return ResponseEntity.status(HttpStatus.CREATED).body(savedNotification);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("message", "Failed to create notification: " + e.getMessage()));
    }
  }

  /**
   * Creates a notification for a customer calling for a waiter.
   *
   * @param tableNumber the table number
   * @return the created notification or an error response
   */
  @PostMapping("/customer-call/{tableNumber}")
  @Operation(summary = "Create customer call notification",
      description = "Creates a notification for a customer calling for a waiter")
  @ApiResponse(responseCode = "201", description = "Successfully created notification")
  public ResponseEntity<?> createCustomerCallNotification(
      @Parameter(description = "Table number") @PathVariable Integer tableNumber) {
    try {
      // Create notification
      Notification notification =
          new Notification("Customer at table " + tableNumber + " is calling for assistance",
              NotificationType.CUSTOMER_CALL, tableNumber);

      Notification savedNotification = notificationRepository.save(notification);
      return ResponseEntity.status(HttpStatus.CREATED).body(savedNotification);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("message", "Failed to create notification: " + e.getMessage()));
    }
  }

  /**
   * Marks a notification as read.
   *
   * @param id the ID of the notification to mark as read
   * @return the updated notification or an error response
   */
  @PutMapping("/{id}/read")
  @Operation(summary = "Mark notification as read", description = "Marks a notification as read")
  @ApiResponse(responseCode = "200", description = "Successfully marked notification as read")
  @ApiResponse(responseCode = "404", description = "Notification not found")
  public ResponseEntity<?> markNotificationAsRead(
      @Parameter(description = "Notification ID") @PathVariable Long id) {
    Optional<Notification> notificationOpt = notificationRepository.findById(id);
    if (!notificationOpt.isPresent()) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(Map.of("message", "Notification not found with ID: " + id));
    }

    Notification notification = notificationOpt.get();
    notification.setRead(true);
    Notification updatedNotification = notificationRepository.save(notification);

    return ResponseEntity.ok(updatedNotification);
  }

  /**
   * Marks all notifications as read.
   *
   * @return a success response
   */
  @PutMapping("/read-all")
  @Operation(summary = "Mark all notifications as read",
      description = "Marks all notifications as read")
  @ApiResponse(responseCode = "200", description = "Successfully marked all notifications as read")
  public ResponseEntity<?> markAllNotificationsAsRead() {
    List<Notification> unreadNotifications = notificationRepository.findByReadFalse();

    for (Notification notification : unreadNotifications) {
      notification.setRead(true);
      notificationRepository.save(notification);
    }

    return ResponseEntity.ok(Map.of("message", "All notifications marked as read"));
  }

  /**
   * Deletes a notification.
   *
   * @param id the ID of the notification to delete
   * @return a success response or an error response
   */
  @DeleteMapping("/{id}")
  @Operation(summary = "Delete notification", description = "Deletes a notification")
  @ApiResponse(responseCode = "200", description = "Successfully deleted notification")
  @ApiResponse(responseCode = "404", description = "Notification not found")
  public ResponseEntity<?> deleteNotification(
      @Parameter(description = "Notification ID") @PathVariable Long id) {
    if (!notificationRepository.existsById(id)) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(Map.of("message", "Notification not found with ID: " + id));
    }

    notificationRepository.deleteById(id);
    return ResponseEntity.ok(Map.of("message", "Notification deleted successfully"));
  }
}