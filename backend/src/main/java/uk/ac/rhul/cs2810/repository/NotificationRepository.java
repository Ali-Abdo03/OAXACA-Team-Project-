package uk.ac.rhul.cs2810.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uk.ac.rhul.cs2810.model.Notification;
import uk.ac.rhul.cs2810.model.Notification.NotificationType;

/**
 * Repository interface for Notification entities. Provides methods for CRUD operations on
 * Notification entities.
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

  /**
   * Finds all notifications that have not been read.
   *
   * @return a list of unread notifications
   */
  List<Notification> findByReadFalse();

  /**
   * Finds all notifications of a specific type.
   *
   * @param type the notification type
   * @return a list of notifications of the specified type
   */
  List<Notification> findByType(NotificationType type);

  /**
   * Finds all notifications for a specific order.
   *
   * @param orderId the ID of the order
   * @return a list of notifications for the specified order
   */
  List<Notification> findByOrderId(Long orderId);

  /**
   * Finds all unread notifications of a specific type.
   *
   * @param type the notification type
   * @param read the read status
   * @return a list of notifications matching the criteria
   */
  List<Notification> findByTypeAndRead(NotificationType type, boolean read);

  /**
   * Finds all notifications for a specific table.
   *
   * @param tableNumber the table number
   * @return a list of notifications for the specified table
   */
  List<Notification> findByTableNumber(Integer tableNumber);

  /**
   * Finds all unread notifications for a specific table.
   *
   * @param tableNumber the table number
   * @param read the read status
   * @return a list of notifications matching the criteria
   */
  List<Notification> findByTableNumberAndRead(Integer tableNumber, boolean read);

  /**
   * Finds all notifications ordered by priority (descending) and creation time (descending).
   *
   * @return a list of notifications ordered by priority and creation time
   */
  List<Notification> findAllByOrderByPriorityDescCreatedAtDesc();

  /**
   * Finds all unread notifications ordered by priority (descending) and creation time (descending).
   *
   * @param read the read status
   * @return a list of notifications ordered by priority and creation time
   */
  List<Notification> findByReadOrderByPriorityDescCreatedAtDesc(boolean read);
}
