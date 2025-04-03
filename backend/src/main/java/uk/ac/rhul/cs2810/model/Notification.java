package uk.ac.rhul.cs2810.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * The {@code Notification} class represents a notification in the restaurant's notification system.
 * It contains information about the notification such as message, type, timestamp, read status, and
 * the associated order. This class is mapped to the {@code notifications} table in the database.
 *
 * @author Restaurant Management System
 * @version 1.1
 */
@Entity
@Table(name = "notifications")
public class Notification {

  /**
   * Enum that represents the type of notification.
   */
  public enum NotificationType {
    ORDER_READY, // Notification for when an order is ready to be served
    ORDER_CONFIRMED, // Notification for when an order is confirmed by kitchen staff
    ORDER_CANCELLED, // Notification for when an order is cancelled
    WAITER_HELP, // Notification for when a waiter needs help with a customer
    CUSTOMER_CALL // Notification for when a customer calls for a waiter
  }

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String message;

  @Column(name = "notification_type", nullable = false)
  private NotificationType type;

  @Column(name = "created_at", nullable = false)
  private String createdAt;

  @Column(name = "is_read", nullable = false)
  private boolean read;

  @ManyToOne
  @JoinColumn(name = "order_id", nullable = true)
  private Order order;

  @Column(name = "table_number", nullable = true)
  private Integer tableNumber;

  @Column(name = "priority", nullable = true)
  private Integer priority;

  /**
   * Default constructor for Notification. Required by JPA.
   */
  public Notification() {
    this.createdAt = LocalDateTime.now().toString();
    this.read = false;
    this.priority = 1; // Default priority
  }

  /**
   * Constructs a Notification with specified message, type, and order.
   *
   * @param message the notification message
   * @param type the notification type
   * @param order the associated order
   */
  public Notification(String message, NotificationType type, Order order) {
    this.message = message;
    this.type = type;
    this.order = order;
    if (order != null && order.getTableNumber() != null) {
      this.tableNumber = order.getTableNumber();
    }
    this.createdAt = LocalDateTime.now().toString();
    this.read = false;
    this.priority = getPriorityForType(type);
  }

  /**
   * Constructs a Notification with specified message, type, and table number. Used for
   * notifications that are not associated with a specific order.
   *
   * @param message the notification message
   * @param type the notification type
   * @param tableNumber the table number
   */
  public Notification(String message, NotificationType type, Integer tableNumber) {
    this.message = message;
    this.type = type;
    this.tableNumber = tableNumber;
    this.createdAt = LocalDateTime.now().toString();
    this.read = false;
    this.priority = getPriorityForType(type);
  }

  /**
   * Gets the ID of this notification.
   *
   * @return the ID
   */
  public Long getId() {
    return id;
  }

  /**
   * Sets the ID of this notification.
   *
   * @param id the ID to set
   */
  public void setId(Long id) {
    this.id = id;
  }

  /**
   * Gets the message of this notification.
   *
   * @return the message
   */
  public String getMessage() {
    return message;
  }

  /**
   * Sets the message of this notification.
   *
   * @param message the message to set
   */
  public void setMessage(String message) {
    this.message = message;
  }

  /**
   * Gets the type of this notification.
   *
   * @return the notification type
   */
  public NotificationType getType() {
    return type;
  }

  /**
   * Sets the type of this notification.
   *
   * @param type the notification type to set
   */
  public void setType(NotificationType type) {
    this.type = type;
    this.priority = getPriorityForType(type);
  }

  /**
   * Gets the creation timestamp of this notification.
   *
   * @return the creation timestamp
   */
  public String getCreatedAt() {
    return createdAt;
  }

  /**
   * Sets the creation timestamp of this notification.
   *
   * @param createdAt the creation timestamp to set
   */
  public void setCreatedAt(String createdAt) {
    this.createdAt = createdAt;
  }

  /**
   * Checks if this notification has been read.
   *
   * @return true if the notification has been read, false otherwise
   */
  public boolean isRead() {
    return read;
  }

  /**
   * Sets whether this notification has been read.
   *
   * @param read true if the notification has been read, false otherwise
   */
  public void setRead(boolean read) {
    this.read = read;
  }

  /**
   * Gets the order associated with this notification.
   *
   * @return the associated order
   */
  public Order getOrder() {
    return order;
  }

  /**
   * Sets the order associated with this notification.
   *
   * @param order the order to associate with this notification
   */
  public void setOrder(Order order) {
    this.order = order;
    if (order != null && order.getTableNumber() != null) {
      this.tableNumber = order.getTableNumber();
    }
  }

  /**
   * Gets the table number associated with this notification.
   *
   * @return the table number
   */
  public Integer getTableNumber() {
    return tableNumber;
  }

  /**
   * Sets the table number associated with this notification.
   *
   * @param tableNumber the table number to set
   */
  public void setTableNumber(Integer tableNumber) {
    this.tableNumber = tableNumber;
  }

  /**
   * Gets the priority of this notification.
   *
   * @return the priority
   */
  public Integer getPriority() {
    return priority;
  }

  /**
   * Sets the priority of this notification.
   *
   * @param priority the priority to set
   */
  public void setPriority(Integer priority) {
    this.priority = priority;
  }

  /**
   * Determines the priority based on notification type. Higher numbers indicate higher priority.
   *
   * @param type the notification type
   * @return the priority level
   */
  private int getPriorityForType(NotificationType type) {
    switch (type) {
      case CUSTOMER_CALL:
        return 3; // Highest priority
      case WAITER_HELP:
        return 2; // Medium priority
      case ORDER_READY:
        return 2; // Medium priority
      case ORDER_CONFIRMED:
        return 1; // Lower priority
      case ORDER_CANCELLED:
        return 1; // Lower priority
      default:
        return 1; // Default priority
    }
  }
}

