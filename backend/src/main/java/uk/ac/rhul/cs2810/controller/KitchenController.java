package uk.ac.rhul.cs2810.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.dto.ItemAvailabilityRequest;
import uk.ac.rhul.cs2810.dto.OrderConfirmationRequest;
import uk.ac.rhul.cs2810.model.Order;
import uk.ac.rhul.cs2810.model.Order.OrderStatus;
import uk.ac.rhul.cs2810.model.OrderItem;
import uk.ac.rhul.cs2810.repository.OrderItemRepository;
import uk.ac.rhul.cs2810.repository.OrderRepository;

/**
 * REST controller for kitchen staff operations. Provides endpoints for confirming orders and
 * managing item availability.
 *
 * @author Restaurant Management System
 * @version 1.0
 */
@RestController
@RequestMapping("/kitchen")
@CrossOrigin(origins = "http://localhost:3000")
@Tag(name = "Kitchen", description = "Kitchen Staff Operations API")
public class KitchenController {

  @Autowired
  private OrderRepository orderRepository;

  @Autowired
  private OrderItemRepository orderItemRepository;

  /**
   * Retrieves all pending orders that need confirmation by kitchen staff.
   *
   * @return a list of pending orders
   */
  @GetMapping("/pending-orders")
  @Operation(summary = "Get pending orders",
      description = "Retrieves all pending orders that need confirmation by kitchen staff")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved pending orders")
  public List<Order> getPendingOrders() {
    List<Order> pendingOrders = orderRepository.findByStatus(OrderStatus.PENDING);

    // Ensure all data is loaded and accessible (handle lazy loading)
    for (Order order : pendingOrders) {
      if (order.getItems() != null) {
        // Force initialization of items collection
        order.getItems().size();

        // Force initialization of menu items
        for (OrderItem item : order.getItems()) {
          if (item.getMenuItem() != null) {
            // Access properties to ensure they're loaded
            item.getMenuItem().getName();
            item.getMenuItem().getPrice();
          }
        }
      }
    }

    return pendingOrders;
  }

  /**
   * Updates the availability of a specific order item.
   *
   * @param request the item availability request
   * @return the updated order item or an error response
   */
  @PutMapping("/item-availability")
  @Operation(summary = "Update item availability",
      description = "Updates the availability of a specific order item")
  @ApiResponse(responseCode = "200", description = "Item availability successfully updated")
  @ApiResponse(responseCode = "404", description = "Order item not found")
  public ResponseEntity<?> updateItemAvailability(@RequestBody ItemAvailabilityRequest request) {
    try {
      Optional<OrderItem> itemOpt = orderItemRepository.findById(request.getOrderItemId());
      if (!itemOpt.isPresent()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("message", "Order item not found with ID: " + request.getOrderItemId()));
      }

      OrderItem item = itemOpt.get();
      item.setAvailabilityConfirmed(request.isAvailable());
      OrderItem updatedItem = orderItemRepository.save(item);

      return ResponseEntity.ok(updatedItem);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("message", "Failed to update item availability: " + e.getMessage()));
    }
  }

  /**
   * Confirms an order by updating the availability of all items and changing the order status. If
   * some items are unavailable, they are removed from the order and the total price is adjusted.
   *
   * @param request the order confirmation request
   * @return the confirmed order or an error response
   */
  @PutMapping("/confirm-order")
  @Operation(summary = "Confirm order",
      description = "Confirms an order by updating the availability of all items and changing the "
          + "order status")
  @ApiResponse(responseCode = "200", description = "Order successfully confirmed")
  @ApiResponse(responseCode = "404", description = "Order not found")
  @ApiResponse(responseCode = "400", description = "Invalid order confirmation")
  public ResponseEntity<?> confirmOrder(@RequestBody OrderConfirmationRequest request) {
    try {
      Optional<Order> orderOpt = orderRepository.findById(request.getOrderId());
      if (!orderOpt.isPresent()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("message", "Order not found with ID: " + request.getOrderId()));
      }

      Order order = orderOpt.get();

      // Check if order is in PENDING status
      if (order.getStatus() != OrderStatus.PENDING) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message",
            "Only PENDING orders can be confirmed. Current status: " + order.getStatus()));
      }

      // Update item availabilities
      if (request.getItemAvailabilities() != null) {
        for (ItemAvailabilityRequest itemRequest : request.getItemAvailabilities()) {
          Optional<OrderItem> itemOpt = orderItemRepository.findById(itemRequest.getOrderItemId());
          if (itemOpt.isPresent()) {
            OrderItem item = itemOpt.get();
            // Verify the item belongs to this order
            if (item.getOrder().getId().equals(order.getId())) {
              item.setAvailabilityConfirmed(itemRequest.isAvailable());
              orderItemRepository.save(item);
            }
          }
        }
      }

      // Get all items and filter out unavailable ones
      List<OrderItem> allItems = order.getItems();
      List<OrderItem> availableItems =
          allItems.stream().filter(OrderItem::isAvailabilityConfirmed).collect(Collectors.toList());

      // Remove unavailable items from the order
      List<OrderItem> unavailableItems = allItems.stream()
          .filter(item -> !item.isAvailabilityConfirmed()).collect(Collectors.toList());

      for (OrderItem item : unavailableItems) {
        order.removeOrderItem(item);
        orderItemRepository.delete(item);
      }

      // Recalculate total price based on available items
      double newTotalPrice =
          availableItems.stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();

      order.setTotalPrice(newTotalPrice);

      // Update order status to PREPARING (skip CONFIRMED if it's not in the database)
      // This is a temporary workaround until the database schema is updated
      order.setStatus(OrderStatus.PREPARING);
      order.setConfirmedTime(LocalDateTime.now().toString());
      Order confirmedOrder = orderRepository.save(order);

      return ResponseEntity.ok(confirmedOrder);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("message", "Failed to confirm order: " + e.getMessage()));
    }
  }

  /**
   * Retrieves all confirmed orders that are ready to be prepared. Since CONFIRMED status is not yet
   * in the database, we'll use PREPARING status as a workaround.
   *
   * @return a list of confirmed orders
   */
  @GetMapping("/confirmed-orders")
  @Operation(summary = "Get confirmed orders",
      description = "Retrieves all confirmed orders that are ready to be prepared")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved confirmed orders")
  public List<Order> getConfirmedOrders() {
    // Temporary workaround: use PREPARING status instead of CONFIRMED
    List<Order> confirmedOrders = orderRepository.findByStatus(OrderStatus.PREPARING);

    // Ensure all data is loaded and accessible (handle lazy loading)
    for (Order order : confirmedOrders) {
      if (order.getItems() != null) {
        // Force initialization of items collection
        order.getItems().size();

        // Force initialization of menu items
        for (OrderItem item : order.getItems()) {
          if (item.getMenuItem() != null) {
            // Access properties to ensure they're loaded
            item.getMenuItem().getName();
            item.getMenuItem().getPrice();
          }
        }
      }
    }

    return confirmedOrders;
  }

  /**
   * Starts preparing a confirmed order by changing its status to PREPARING. Since we're already
   * using PREPARING status as a workaround, this will update to READY.
   *
   * @param orderId the ID of the order to prepare
   * @return the updated order or an error response
   */
  @PutMapping("/{orderId}/prepare")
  @Operation(summary = "Start preparing order",
      description = "Starts preparing a confirmed order by changing its status to PREPARING")
  @ApiResponse(responseCode = "200", description = "Order status successfully updated to PREPARING")
  @ApiResponse(responseCode = "404", description = "Order not found")
  @ApiResponse(responseCode = "400", description = "Invalid order status transition")
  public ResponseEntity<?> startPreparingOrder(
      @Parameter(description = "Order ID") @PathVariable Long orderId) {
    try {
      Optional<Order> orderOpt = orderRepository.findById(orderId);
      if (!orderOpt.isPresent()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("message", "Order not found with ID: " + orderId));
      }

      Order order = orderOpt.get();

      // Check if order is in PREPARING status (our temporary workaround for CONFIRMED)
      if (order.getStatus() != OrderStatus.PREPARING) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message",
            "Only CONFIRMED orders can be prepared. Current status: " + order.getStatus()));
      }

      // Update order status to READY
      order.setStatus(OrderStatus.READY);
      Order updatedOrder = orderRepository.save(order);
      return ResponseEntity.ok(updatedOrder);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("message", "Failed to update order status: " + e.getMessage()));
    }
  }
}