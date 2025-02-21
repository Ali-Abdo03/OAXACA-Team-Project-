package uk.ac.rhul.cs2810.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.model.Order;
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
   * Handles HTTP POST requests to place a new order.
   * Specifies the summary, description, and response details.
   */
  @PostMapping
  @Operation(summary = "Place an order", description = "Creates a new order")
  @ApiResponse(responseCode = "201", description = "Order successfully created")
  public ResponseEntity<Order> placeOrder(@RequestBody Order order) {
    // Set creation date if not set
    if (order.getOrderDate() == null) {
      order.setOrderDate(LocalDateTime.now().toString());
    }
    
    
        
    //Set initial status
    order.setStatus(Order.OrderStatus.PENDING);
        
    //Calculate total price
    double totalPrice = 0.0;
    for (OrderItem item : order.getItems()) {
      totalPrice += item.getPrice() * item.getQuantity();
    }
    order.setTotalPrice(totalPrice);
        
    //Save and return the order 
    Order savedOrder = orderRepository.save(order);
    return ResponseEntity.status(201).body(savedOrder);
  }
}
