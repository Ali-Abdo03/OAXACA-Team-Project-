package uk.ac.rhul.cs2810.controller;

import java.util.ArrayList;
import java.util.HashMap;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import uk.ac.rhul.cs2810.model.MenuItem;
import uk.ac.rhul.cs2810.model.Order;
import uk.ac.rhul.cs2810.model.Order.OrderStatus;
import uk.ac.rhul.cs2810.model.OrderItem;
import uk.ac.rhul.cs2810.repository.MenuItemRepository;
import uk.ac.rhul.cs2810.repository.OrderRepository;

@SpringBootTest
@AutoConfigureTestDatabase
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class OrderControllerTest {

  @Autowired
  private OrderRepository orderRepository;

  @Autowired
  private MenuItemRepository menuItemRepository;
    
  @Autowired
  private OrderController orderController;

  private Order testOrder;
  private MenuItem testMenuItem;

  @BeforeEach
  void setUp() {
    // Clear repositories
    orderRepository.deleteAll();
    menuItemRepository.deleteAll();
    
    // Create and save a menu item first
    testMenuItem = new MenuItem("Test Item", MenuItem.Category.Mains, 10.99, "Test Description");
    testMenuItem = menuItemRepository.save(testMenuItem);
        
    // Create the order
    testOrder = new Order();
    testOrder.setOrderDate("2024-02-14");
    testOrder.setTableNumber(7);
    testOrder.setStatus(OrderStatus.PENDING);
    testOrder.setTotalPrice(testMenuItem.getPrice() * 2);
    
    // Save the order first to get an ID
    testOrder = orderRepository.save(testOrder);
    
    // Create order item with saved menu item and order
    OrderItem orderItem = new OrderItem();
    orderItem.setMenuItem(testMenuItem);
    orderItem.setQuantity(2);
    orderItem.setPrice(testMenuItem.getPrice());
    orderItem.setOrder(testOrder);
    
    // Set up order's items
    List<OrderItem> items = new ArrayList<>();
    items.add(orderItem);
    testOrder.setItems(items);
    
    // Save the order again with the items
    testOrder = orderRepository.save(testOrder);
    
    // Verify the order was saved correctly
    assertNotNull(testOrder.getId());
  }

  @Test
  void testPlaceOrder() {
    // Create a new order for this test
    Order newOrder = new Order();
    newOrder.setOrderDate("2024-02-15");
    newOrder.setTableNumber(8);
    
    // Create and save the order first to get an ID
    newOrder = orderRepository.save(newOrder);
    
    OrderItem orderItem = new OrderItem();
    orderItem.setMenuItem(testMenuItem);
    orderItem.setQuantity(3);
    orderItem.setPrice(testMenuItem.getPrice());
    orderItem.setOrder(newOrder);
    
    List<OrderItem> items = new ArrayList<>();
    items.add(orderItem);
    newOrder.setItems(items);
    
    // Place the order using controller
    Order savedOrder = orderController.placeOrder(newOrder).getBody();
      
    // Verify the order was saved
    assertNotNull(savedOrder);
    assertNotNull(savedOrder.getId());
    assertEquals("2024-02-15", savedOrder.getOrderDate());
    assertEquals(1, savedOrder.getItems().size());
    assertEquals(testMenuItem.getPrice() * 3, savedOrder.getTotalPrice());
    assertEquals(OrderStatus.PENDING, savedOrder.getStatus());
    assertEquals(8, savedOrder.getTableNumber());
  }
  
  @Test
  void testGetAllOrders() {
    // Get all orders
    List<Order> orders = orderController.getAllOrders();
    
    // Verify the order list contains our test order
    assertEquals(1, orders.size());
    assertEquals(testOrder.getId(), orders.get(0).getId());
  }
  
  @Test
  void testUpdateOrderStatus_Success() {
    // Create status update map
    Map<String, String> statusUpdate = new HashMap<>();
    statusUpdate.put("status", "PREPARING");
    
    // Update order status
    ResponseEntity<?> response = orderController.updateOrderStatus(testOrder.getId(), statusUpdate);
    
    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode());
    Order updatedOrder = (Order) response.getBody();
    assertEquals(OrderStatus.PREPARING, updatedOrder.getStatus());
    
    // Verify the order was updated in the database
    Order dbOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(dbOrder);
    assertEquals(OrderStatus.PREPARING, dbOrder.getStatus());
  }
  
  @Test
  void testUpdateOrderStatus_OrderNotFound() {
    // Create status update map
    Map<String, String> statusUpdate = new HashMap<>();
    statusUpdate.put("status", "PREPARING");
    
    // Update non-existent order
    ResponseEntity<?> response = orderController.updateOrderStatus(999L, statusUpdate);
    
    // Verify the response
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Order not found"));
  }
  
  @Test
  void testUpdateOrderStatus_InvalidStatus() {
    // Create status update map with invalid status
    Map<String, String> statusUpdate = new HashMap<>();
    statusUpdate.put("status", "INVALID_STATUS");
    
    // Update order with invalid status
    ResponseEntity<?> response = orderController.updateOrderStatus(testOrder.getId(), statusUpdate);
    
    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Invalid status"));
  }
  
  @Test
  void testUpdateOrderStatus_InvalidTransition() {
    // First update to PREPARING
    Map<String, String> statusUpdate1 = new HashMap<>();
    statusUpdate1.put("status", "PREPARING");
    orderController.updateOrderStatus(testOrder.getId(), statusUpdate1);
    
    // Then try to update to COMPLETED (skipping READY)
    Map<String, String> statusUpdate2 = new HashMap<>();
    statusUpdate2.put("status", "COMPLETED");
    ResponseEntity<?> response = orderController.updateOrderStatus(testOrder.getId(), statusUpdate2);
    
    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Invalid status transition"));
  }
  
  @Test
  void testCancelOrder_Success() {
    // Cancel the order
    ResponseEntity<?> response = orderController.cancelOrder(testOrder.getId());
    
    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode());
    Order cancelledOrder = (Order) response.getBody();
    assertEquals(OrderStatus.CANCELLED, cancelledOrder.getStatus());
    
    // Verify the order was updated in the database
    Order dbOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(dbOrder);
    assertEquals(OrderStatus.CANCELLED, dbOrder.getStatus());
  }
  
  @Test
  void testCancelOrder_OrderNotFound() {
    // Cancel non-existent order
    ResponseEntity<?> response = orderController.cancelOrder(999L);
    
    // Verify the response
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Order not found"));
  }
  
  @Test
  void testCancelOrder_CompletedOrder() {
    // First update to COMPLETED (through all required states)
    Map<String, String> statusUpdate1 = new HashMap<>();
    statusUpdate1.put("status", "PREPARING");
    orderController.updateOrderStatus(testOrder.getId(), statusUpdate1);
    
    Map<String, String> statusUpdate2 = new HashMap<>();
    statusUpdate2.put("status", "READY");
    orderController.updateOrderStatus(testOrder.getId(), statusUpdate2);
    
    Map<String, String> statusUpdate3 = new HashMap<>();
    statusUpdate3.put("status", "COMPLETED");
    orderController.updateOrderStatus(testOrder.getId(), statusUpdate3);
    
    // Then try to cancel
    ResponseEntity<?> response = orderController.cancelOrder(testOrder.getId());
    
    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Cannot cancel a completed order"));
  }
  
  @Test
  void testGetOrdersByStatus() {
    // Create a second order with different status
    Order secondOrder = new Order();
    secondOrder.setOrderDate("2024-02-16");
    secondOrder.setTableNumber(9);
    secondOrder.setStatus(OrderStatus.PREPARING);
    
    // Save the order first to get an ID
    secondOrder = orderRepository.save(secondOrder);
    
    OrderItem orderItem = new OrderItem();
    orderItem.setMenuItem(testMenuItem);
    orderItem.setQuantity(1);
    orderItem.setPrice(testMenuItem.getPrice());
    orderItem.setOrder(secondOrder);
    
    List<OrderItem> items = new ArrayList<>();
    items.add(orderItem);
    secondOrder.setItems(items);
    
    secondOrder = orderRepository.save(secondOrder);
    
    // Get orders by PENDING status
    ResponseEntity<?> pendingResponse = orderController.getOrdersByStatus("PENDING");
    List<Order> pendingOrders = (List<Order>) pendingResponse.getBody();
    
    // Verify PENDING orders
    assertEquals(HttpStatus.OK, pendingResponse.getStatusCode());
    assertEquals(1, pendingOrders.size());
    assertEquals(testOrder.getId(), pendingOrders.get(0).getId());
    
    // Get orders by PREPARING status
    ResponseEntity<?> preparingResponse = orderController.getOrdersByStatus("PREPARING");
    List<Order> preparingOrders = (List<Order>) preparingResponse.getBody();
    
    // Verify PREPARING orders
    assertEquals(HttpStatus.OK, preparingResponse.getStatusCode());
    assertEquals(1, preparingOrders.size());
    assertEquals(secondOrder.getId(), preparingOrders.get(0).getId());
  }
  
  @Test
  void testGetOrdersByStatus_InvalidStatus() {
    // Get orders by invalid status
    ResponseEntity<?> response = orderController.getOrdersByStatus("INVALID_STATUS");
    
    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Invalid status"));
  }
  
  @Test
  void testGetOrdersByTable() {
    // Create a second order with different table
    Order secondOrder = new Order();
    secondOrder.setOrderDate("2024-02-16");
    secondOrder.setTableNumber(10);
    
    // Save the order first to get an ID
    secondOrder = orderRepository.save(secondOrder);
    
    OrderItem orderItem = new OrderItem();
    orderItem.setMenuItem(testMenuItem);
    orderItem.setQuantity(1);
    orderItem.setPrice(testMenuItem.getPrice());
    orderItem.setOrder(secondOrder);
    
    List<OrderItem> items = new ArrayList<>();
    items.add(orderItem);
    secondOrder.setItems(items);
    
    secondOrder = orderRepository.save(secondOrder);
    
    // Get orders for table 7
    List<Order> table7Orders = orderController.getOrdersByTable(7);
    
    // Verify table 7 orders
    assertEquals(1, table7Orders.size());
    assertEquals(testOrder.getId(), table7Orders.get(0).getId());
    
    // Get orders for table 10
    List<Order> table10Orders = orderController.getOrdersByTable(10);
    
    // Verify table 10 orders
    assertEquals(1, table10Orders.size());
    assertEquals(secondOrder.getId(), table10Orders.get(0).getId());
  }
  
  @Test
  void testGetOrdersByTableAndStatus() {
    // Create orders with different combinations of table and status
    
    // Table 7, PREPARING
    Order order2 = new Order();
    order2.setOrderDate("2024-02-16");
    order2.setTableNumber(7);
    order2.setStatus(OrderStatus.PREPARING);
    order2 = orderRepository.save(order2);
    
    // Table 8, PENDING
    Order order3 = new Order();
    order3.setOrderDate("2024-02-16");
    order3.setTableNumber(8);
    order3.setStatus(OrderStatus.PENDING);
    order3 = orderRepository.save(order3);
    
    // Get orders for table 7 with PENDING status
    ResponseEntity<?> response = orderController.getOrdersByTableAndStatus(7, "PENDING");
    List<Order> orders = (List<Order>) response.getBody();
    
    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(1, orders.size());
    assertEquals(testOrder.getId(), orders.get(0).getId());
  }
  
  @Test
  void testGetOrdersByTableAndStatus_InvalidStatus() {
    // Get orders by invalid status
    ResponseEntity<?> response = orderController.getOrdersByTableAndStatus(7, "INVALID_STATUS");
    
    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Invalid status"));
  }
  
  @Test
  void testCompleteOrderWorkflow() {
    // Test the complete workflow: PENDING -> PREPARING -> READY -> COMPLETED
    
    // Initial state should be PENDING
    Order initialOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(initialOrder);
    assertEquals(OrderStatus.PENDING, initialOrder.getStatus());
    
    // Update to PREPARING
    Map<String, String> update1 = new HashMap<>();
    update1.put("status", "PREPARING");
    orderController.updateOrderStatus(testOrder.getId(), update1);
    
    Order preparingOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(preparingOrder);
    assertEquals(OrderStatus.PREPARING, preparingOrder.getStatus());
    
    // Update to READY
    Map<String, String> update2 = new HashMap<>();
    update2.put("status", "READY");
    orderController.updateOrderStatus(testOrder.getId(), update2);
    
    Order readyOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(readyOrder);
    assertEquals(OrderStatus.READY, readyOrder.getStatus());
    
    // Update to COMPLETED
    Map<String, String> update3 = new HashMap<>();
    update3.put("status", "COMPLETED");
    orderController.updateOrderStatus(testOrder.getId(), update3);
    
    Order completedOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(completedOrder);
    assertEquals(OrderStatus.COMPLETED, completedOrder.getStatus());
  }
}