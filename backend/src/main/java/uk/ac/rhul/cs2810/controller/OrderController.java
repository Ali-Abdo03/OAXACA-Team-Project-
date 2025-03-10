package uk.ac.rhul.cs2810.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.model.Order;
import uk.ac.rhul.cs2810.model.Order.OrderStatus;
import uk.ac.rhul.cs2810.model.OrderItem;
import uk.ac.rhul.cs2810.repository.MenuItemRepository;
import uk.ac.rhul.cs2810.repository.OrderRepository;

/**
 * REST controller for managing orders in a restaurant.
 *
 */
@RestController
@RequestMapping("/orders")
@CrossOrigin(origins = "http://localhost:3000")
@Tag(name = "Orders", description = "Restaurant Order Management API")



public class OrderController {
  @Autowired
  private OrderRepository orderRepository;

  @Autowired
  private MenuItemRepository menuItemRepository;

  @GetMapping
  @Operation(summary = "Get all orders", description = "Retrieves all orders from the database")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved all orders")
  public List<Order> getAllOrders() {
    return orderRepository.findAll();
  }

  /**
   * Handles HTTP POST requests to place a new order. Specifies the summary, description, and
   * response details.
   */
  @PostMapping
  @Operation(summary = "Place an order", description = "Creates a new order")
  @ApiResponse(responseCode = "201", description = "Order successfully created")
  public ResponseEntity<Order> placeOrder(@RequestBody Order order) {
    // Set creation date if not set
    if (order.getOrderDate() == null) {
      order.setOrderDate(LocalDateTime.now().toString());
    }



    // Set initial status
    order.setStatus(Order.OrderStatus.PENDING);

    // Calculate total price
    double totalPrice = 0.0;
    for (OrderItem item : order.getItems()) {
      totalPrice += item.getPrice() * item.getQuantity();
    }
    order.setTotalPrice(totalPrice);

    // Save and return the order
    Order savedOrder = orderRepository.save(order);
    return ResponseEntity.status(201).body(savedOrder);
  }
  
  /**
   * Updates the status of an existing order.
   *
   * @param id the ID of the order to update
   * @param statusUpdate a map containing the new status
   * @return the updated order or an error response
   */
  @PutMapping("/{id}/status")
  @Operation(summary = "Update order status",
      description = "Updates the status of an existing order")
  @ApiResponse(responseCode = "200", description = "Order status successfully updated")
  @ApiResponse(responseCode = "404", description = "Order not found")
  @ApiResponse(responseCode = "400", description = "Invalid status provided")
  public ResponseEntity<?> updateOrderStatus(
      @Parameter(description = "Order ID") @PathVariable Long id,
      @RequestBody Map<String, String> statusUpdate) {

    Optional<Order> orderOpt = orderRepository.findById(id);
    if (!orderOpt.isPresent()) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(Map.of("message", "Order not found with ID: " + id));
    }

    Order order = orderOpt.get();
    String newStatusStr = statusUpdate.get("status");

    try {
      OrderStatus newStatus = OrderStatus.valueOf(newStatusStr.toUpperCase());

      // Validate status transition
      if (!isValidStatusTransition(order.getStatus(), newStatus)) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message",
            "Invalid status transition from " + order.getStatus() + " to " + newStatus));
      }

      order.setStatus(newStatus);
      Order updatedOrder = orderRepository.save(order);
      return ResponseEntity.ok(updatedOrder);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(Map.of("message", "Invalid status: " + newStatusStr));
    }
  }

  /**
   * Cancels an existing order by setting its status to CANCELLED.
   *
   * @param id the ID of the order to cancel
   * @return the cancelled order or a 404 error if the order is not found
   */
  @PutMapping("/{id}/cancel")
  @Operation(summary = "Cancel order", description = "Cancels an existing order")
  @ApiResponse(responseCode = "200", description = "Order successfully cancelled")
  @ApiResponse(responseCode = "404", description = "Order not found")
  public ResponseEntity<?> cancelOrder(@Parameter(description = "Order ID") @PathVariable Long id) {
    Optional<Order> orderOpt = orderRepository.findById(id);
    if (!orderOpt.isPresent()) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(Map.of("message", "Order not found with ID: " + id));
    }

    Order order = orderOpt.get();

    // Only allow cancellation of orders that are not completed
    if (order.getStatus() == OrderStatus.COMPLETED) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(Map.of("message", "Cannot cancel a completed order"));
    }

    order.setStatus(OrderStatus.CANCELLED);
    Order cancelledOrder = orderRepository.save(order);
    return ResponseEntity.ok(cancelledOrder);
  }

  /**
   * Retrieves all orders with the specified status.
   *
   * @param status the status to filter by
   * @return a list of orders with the specified status
   */
  @GetMapping("/status/{status}")
  @Operation(summary = "Get orders by status",
      description = "Retrieves all orders with the specified status")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved orders")
  @ApiResponse(responseCode = "400", description = "Invalid status provided")
  public ResponseEntity<?> getOrdersByStatus(
      @Parameter(description = "Order status") @PathVariable String status) {
    try {
      OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
      List<Order> orders = orderRepository.findByStatus(orderStatus);
      return ResponseEntity.ok(orders);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(Map.of("message", "Invalid status: " + status));
    }
  }

  /**
   * Retrieves all orders for the specified table.
   *
   * @param tableNumber the table number to filter by
   * @return a list of orders for the specified table
   */
  @GetMapping("/table/{tableNumber}")
  @Operation(summary = "Get orders by table",
      description = "Retrieves all orders for the specified table")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved orders")
  public List<Order> getOrdersByTable(
      @Parameter(description = "Table number") @PathVariable Integer tableNumber) {
    return orderRepository.findByTableNumber(tableNumber);
  }

  /**
   * Retrieves all orders for the specified table with the specified status.
   *
   * @param tableNumber the table number to filter by
   * @param status the status to filter by
   * @return a list of orders for the specified table with the specified status
   */
  @GetMapping("/table/{tableNumber}/status/{status}")
  @Operation(summary = "Get orders by table and status",
      description = "Retrieves all orders for the specified table with the specified status")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved orders")
  @ApiResponse(responseCode = "400", description = "Invalid status provided")
  public ResponseEntity<?> getOrdersByTableAndStatus(
      @Parameter(description = "Table number") @PathVariable Integer tableNumber,
      @Parameter(description = "Order status") @PathVariable String status) {
    try {
      OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
      List<Order> orders = orderRepository.findByTableNumberAndStatus(tableNumber, orderStatus);
      return ResponseEntity.ok(orders);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(Map.of("message", "Invalid status: " + status));
    }
  }

  /**
   * Validates if a status transition is allowed.
   *
   * @param currentStatus the current status of the order
   * @param newStatus the new status to transition to
   * @return true if the transition is valid, false otherwise
   */
  private boolean isValidStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
    switch (currentStatus) {
      case PENDING:
        return newStatus == OrderStatus.PREPARING || newStatus == OrderStatus.CANCELLED;
      case PREPARING:
        return newStatus == OrderStatus.READY || newStatus == OrderStatus.CANCELLED;
      case READY:
        return newStatus == OrderStatus.COMPLETED || newStatus == OrderStatus.CANCELLED;
      case COMPLETED:
      case CANCELLED:
        return false; // Cannot transition from these terminal states
      default:
        return false;
    }
  }
}
