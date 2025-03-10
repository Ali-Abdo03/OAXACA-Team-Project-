package uk.ac.rhul.cs2810.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uk.ac.rhul.cs2810.model.Order;
import uk.ac.rhul.cs2810.model.Order.OrderStatus;

/**
 * Repository interface for Order entities.
 * Provides methods to interact with the orders table in the database.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
  
  /**
   * Finds all orders with the specified status.
   *
   * @param status the status to filter by
   * @return a list of orders with the specified status
   */
  List<Order> findByStatus(OrderStatus status);
  
  /**
   * Finds all orders for the specified table.
   *
   * @param tableNumber the table number to filter by
   * @return a list of orders for the specified table
   */
  List<Order> findByTableNumber(Integer tableNumber);
  
  /**
   * Finds all orders for the specified table with the specified status.
   *
   * @param tableNumber the table number to filter by
   * @param status the status to filter by
   * @return a list of orders for the specified table with the specified status
   */
  List<Order> findByTableNumberAndStatus(Integer tableNumber, OrderStatus status);
}

