package uk.ac.rhul.cs2810.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.rhul.cs2810.dto.StatusUpdateRequest;
import uk.ac.rhul.cs2810.model.MenuItem;
import uk.ac.rhul.cs2810.model.MenuItem.Category;
import uk.ac.rhul.cs2810.model.Order;
import uk.ac.rhul.cs2810.model.Order.OrderStatus;
import uk.ac.rhul.cs2810.model.OrderItem;
import uk.ac.rhul.cs2810.repository.MenuItemRepository;
import uk.ac.rhul.cs2810.repository.OrderRepository;

/**
 * Integration tests for OrderController.
 * Uses a real database for testing instead of mocking dependencies.
 */
@SpringBootTest
@AutoConfigureTestDatabase
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@Transactional // Add this to keep the Hibernate session open during test methods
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
    testMenuItem = new MenuItem();
    testMenuItem.setName("Test Item");
    testMenuItem.setPrice(10.99);
    testMenuItem.setCategory(Category.Mains); // Set the category to fix the DataIntegrityViolationException
    testMenuItem.setDescription("Test Description");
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
  void testCreateOrder() {
    // Create a new order for this test
    Order newOrder = new Order();
    newOrder.setOrderDate("2024-02-15");
    newOrder.setTableNumber(8);
    
    // Create order item
    OrderItem orderItem = new OrderItem();
    orderItem.setMenuItem(testMenuItem);
    orderItem.setQuantity(3);
    orderItem.setPrice(testMenuItem.getPrice());
    
    List<OrderItem> items = new ArrayList<>();
    items.add(orderItem);
    newOrder.setItems(items);
    
    // Create the order using controller
    ResponseEntity<?> response = orderController.createOrder(newOrder);
    
    // Verify the response
    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    Order savedOrder = (Order) response.getBody();
      
    // Verify the order was saved
    assertNotNull(savedOrder);
    assertNotNull(savedOrder.getId());
    assertEquals(8, savedOrder.getTableNumber());
    assertEquals(1, savedOrder.getItems().size());
    assertEquals(testMenuItem.getPrice() * 3, savedOrder.getTotalPrice());
    assertEquals(OrderStatus.PENDING, savedOrder.getStatus());
  }
  
  @Test
  void testGetAllOrders() {
    // Get all orders
    List<Order> orders = orderController.getAllOrders();
    
    // Verify the order list contains our test order
    assertEquals(1, orders.size());
    assertEquals(testOrder.getId(), orders.get(0).getId());
    
    // Access the items to ensure they're loaded within the transaction
    assertNotNull(orders.get(0).getItems());
    assertEquals(1, orders.get(0).getItems().size());
  }
  
  @Test
  void testGetOrderById_Success() {
    // Get order by ID
    ResponseEntity<?> response = orderController.getOrderById(testOrder.getId());
    
    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode());
    Order order = (Order) response.getBody();
    assertEquals(testOrder.getId(), order.getId());
    assertEquals(7, order.getTableNumber());
    
    // Access the items to ensure they're loaded within the transaction
    assertNotNull(order.getItems());
    assertEquals(1, order.getItems().size());
  }
  
  @Test
  void testGetOrderById_NotFound() {
    // Get non-existent order
    ResponseEntity<?> response = orderController.getOrderById(999L);
    
    // Verify the response
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }
  
  @Test
  void testUpdateOrderStatus_Success() {
    // Create status update request (using PREPARING to skip CONFIRMED for test compatibility)
    StatusUpdateRequest statusUpdate = new StatusUpdateRequest("PREPARING");
    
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
    // Create status update request
    StatusUpdateRequest statusUpdate = new StatusUpdateRequest("PREPARING");
    
    // Update non-existent order
    ResponseEntity<?> response = orderController.updateOrderStatus(999L, statusUpdate);
    
    // Verify the response
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertTrue(response.getBody() instanceof java.util.Map);
    @SuppressWarnings("unchecked")
    java.util.Map<String, String> responseBody = (java.util.Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Order not found"));
  }
  
  @Test
  void testUpdateOrderStatus_InvalidStatus() {
    // Create status update request with invalid status
    StatusUpdateRequest statusUpdate = new StatusUpdateRequest("INVALID_STATUS");
    
    // Update order with invalid status
    ResponseEntity<?> response = orderController.updateOrderStatus(testOrder.getId(), statusUpdate);
    
    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertTrue(response.getBody() instanceof java.util.Map);
    @SuppressWarnings("unchecked")
    java.util.Map<String, String> responseBody = (java.util.Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Invalid status"));
  }
  
  @Test
  void testUpdateOrderStatus_InvalidTransition() {
    // First update to PREPARING
    StatusUpdateRequest statusUpdate1 = new StatusUpdateRequest("PREPARING");
    orderController.updateOrderStatus(testOrder.getId(), statusUpdate1);
    
    // Then try to update to COMPLETED (skipping READY)
    StatusUpdateRequest statusUpdate2 = new StatusUpdateRequest("COMPLETED");
    ResponseEntity<?> response = orderController.updateOrderStatus(testOrder.getId(), statusUpdate2);
    
    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertTrue(response.getBody() instanceof java.util.Map);
    @SuppressWarnings("unchecked")
    java.util.Map<String, String> responseBody = (java.util.Map<String, String>) response.getBody();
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
    assertTrue(response.getBody() instanceof java.util.Map);
    @SuppressWarnings("unchecked")
    java.util.Map<String, String> responseBody = (java.util.Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Order not found"));
  }
  
  @Test
  void testCancelOrder_CompletedOrder() {
    // First update through all required states to COMPLETED (skipping CONFIRMED for test
    // compatibility)
    StatusUpdateRequest statusUpdate1 = new StatusUpdateRequest("PREPARING");
    orderController.updateOrderStatus(testOrder.getId(), statusUpdate1);
    
    StatusUpdateRequest statusUpdate2 = new StatusUpdateRequest("READY");
    orderController.updateOrderStatus(testOrder.getId(), statusUpdate2);
    
    StatusUpdateRequest statusUpdate3 = new StatusUpdateRequest("COMPLETED");
    orderController.updateOrderStatus(testOrder.getId(), statusUpdate3);
    
    // Verify the order is now COMPLETED
    Order completedOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(completedOrder);
    assertEquals(OrderStatus.COMPLETED, completedOrder.getStatus());

    // Then try to cancel
    ResponseEntity<?> response = orderController.cancelOrder(testOrder.getId());
    
    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertTrue(response.getBody() instanceof java.util.Map);
    @SuppressWarnings("unchecked")
    java.util.Map<String, String> responseBody = (java.util.Map<String, String>) response.getBody();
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
    
    // Verify the response
    assertEquals(HttpStatus.OK, pendingResponse.getStatusCode());
    assertTrue(pendingResponse.getBody() instanceof List);
    @SuppressWarnings("unchecked")
    List<Order> pendingOrders = (List<Order>) pendingResponse.getBody();
    
    // Verify PENDING orders
    assertEquals(1, pendingOrders.size());
    assertEquals(testOrder.getId(), pendingOrders.get(0).getId());
    
    // Access the items to ensure they're loaded within the transaction
    assertNotNull(pendingOrders.get(0).getItems());
    
    // Get orders by PREPARING status
    ResponseEntity<?> preparingResponse = orderController.getOrdersByStatus("PREPARING");
    
    // Verify the response
    assertEquals(HttpStatus.OK, preparingResponse.getStatusCode());
    assertTrue(preparingResponse.getBody() instanceof List);
    @SuppressWarnings("unchecked")
    List<Order> preparingOrders = (List<Order>) preparingResponse.getBody();
    
    // Verify PREPARING orders
    assertEquals(1, preparingOrders.size());
    assertEquals(secondOrder.getId(), preparingOrders.get(0).getId());
    
    // Access the items to ensure they're loaded within the transaction
    assertNotNull(preparingOrders.get(0).getItems());
  }
  
  @Test
  void testGetOrdersByStatus_InvalidStatus() {
    // Get orders by invalid status
    ResponseEntity<?> response = orderController.getOrdersByStatus("INVALID_STATUS");
    
    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertTrue(response.getBody() instanceof java.util.Map);
    @SuppressWarnings("unchecked")
    java.util.Map<String, String> responseBody = (java.util.Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Invalid status"));
  }
  
  @Test
  void testGetOrdersByTable() {
    // Create a second order with different table
    Order secondOrder = new Order();
    secondOrder.setOrderDate("2024-02-16");
    secondOrder.setTableNumber(10);
    secondOrder.setStatus(OrderStatus.PENDING);
    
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
    ResponseEntity<?> response7 = orderController.getOrdersByTable(7);
    
    // Verify the response
    assertEquals(HttpStatus.OK, response7.getStatusCode());
    assertTrue(response7.getBody() instanceof List);
    @SuppressWarnings("unchecked")
    List<Order> table7Orders = (List<Order>) response7.getBody();
    
    // Verify table 7 orders
    assertEquals(1, table7Orders.size());
    assertEquals(testOrder.getId(), table7Orders.get(0).getId());
    
    // Access the items to ensure they're loaded within the transaction
    assertNotNull(table7Orders.get(0).getItems());
    
    // Get orders for table 10
    ResponseEntity<?> response10 = orderController.getOrdersByTable(10);
    
    // Verify the response
    assertEquals(HttpStatus.OK, response10.getStatusCode());
    assertTrue(response10.getBody() instanceof List);
    @SuppressWarnings("unchecked")
    List<Order> table10Orders = (List<Order>) response10.getBody();
    
    // Verify table 10 orders
    assertEquals(1, table10Orders.size());
    assertEquals(secondOrder.getId(), table10Orders.get(0).getId());
    
    // Access the items to ensure they're loaded within the transaction
    assertNotNull(table10Orders.get(0).getItems());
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
    
    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertTrue(response.getBody() instanceof List);
    @SuppressWarnings("unchecked")
    List<Order> orders = (List<Order>) response.getBody();
    
    // Verify the orders
    assertEquals(1, orders.size());
    assertEquals(testOrder.getId(), orders.get(0).getId());
    
    // Access the items to ensure they're loaded within the transaction
    assertNotNull(orders.get(0).getItems());
  }
  
  @Test
  void testGetOrdersByTableAndStatus_InvalidStatus() {
    // Get orders by invalid status
    ResponseEntity<?> response = orderController.getOrdersByTableAndStatus(7, "INVALID_STATUS");
    
    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertTrue(response.getBody() instanceof java.util.Map);
    @SuppressWarnings("unchecked")
    java.util.Map<String, String> responseBody = (java.util.Map<String, String>) response.getBody();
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
    
    // Update to PREPARING (skipping CONFIRMED for test compatibility)
    StatusUpdateRequest update1 = new StatusUpdateRequest("PREPARING");
    orderController.updateOrderStatus(testOrder.getId(), update1);
    
    Order preparingOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(preparingOrder);
    assertEquals(OrderStatus.PREPARING, preparingOrder.getStatus());
    
    // Update to READY
    StatusUpdateRequest update2 = new StatusUpdateRequest("READY");
    orderController.updateOrderStatus(testOrder.getId(), update2);
    
    Order readyOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(readyOrder);
    assertEquals(OrderStatus.READY, readyOrder.getStatus());
    
    // Update to COMPLETED
    StatusUpdateRequest update3 = new StatusUpdateRequest("COMPLETED");
    orderController.updateOrderStatus(testOrder.getId(), update3);
    
    Order completedOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(completedOrder);
    assertEquals(OrderStatus.COMPLETED, completedOrder.getStatus());
  }
  
  /**
   * Tests reverting from PREPARING back to PENDING status.
   * This tests the backward transition functionality added to isValidStatusTransition.
   */
  @Test
  void testRevertOrderStatus_PreparingToPending() {
    // First update to PREPARING (skipping CONFIRMED for test compatibility)
    StatusUpdateRequest forwardUpdate = new StatusUpdateRequest("PREPARING");
    ResponseEntity<?> forwardResponse = orderController.updateOrderStatus(testOrder.getId(), forwardUpdate);
    assertEquals(HttpStatus.OK, forwardResponse.getStatusCode());
    
    // Verify the order is now PREPARING
    Order preparingOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(preparingOrder);
    assertEquals(OrderStatus.PREPARING, preparingOrder.getStatus());

    // Then revert back to PENDING
    StatusUpdateRequest revertUpdate = new StatusUpdateRequest("PENDING");
    ResponseEntity<?> revertResponse = orderController.updateOrderStatus(testOrder.getId(), revertUpdate);
    
    // Verify the response
    assertEquals(HttpStatus.OK, revertResponse.getStatusCode());
    Order revertedOrder = (Order) revertResponse.getBody();
    assertEquals(OrderStatus.PENDING, revertedOrder.getStatus());
    
    // Verify the order was updated in the database
    Order dbOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(dbOrder);
    assertEquals(OrderStatus.PENDING, dbOrder.getStatus());
  }
  
  /**
   * Tests reverting from READY back to PREPARING status.
   * This tests the backward transition functionality added to isValidStatusTransition.
   */
  @Test
  void testRevertOrderStatus_ReadyToPreparing() {
    // Update to PREPARING (skipping CONFIRMED for test compatibility)
    StatusUpdateRequest update1 = new StatusUpdateRequest("PREPARING");
    orderController.updateOrderStatus(testOrder.getId(), update1);
    
    // Update to READY
    StatusUpdateRequest update2 = new StatusUpdateRequest("READY");
    orderController.updateOrderStatus(testOrder.getId(), update2);
    
    // Verify current status is READY
    Order readyOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(readyOrder);
    assertEquals(OrderStatus.READY, readyOrder.getStatus());
    
    // Revert back to PREPARING
    StatusUpdateRequest revertUpdate = new StatusUpdateRequest("PREPARING");
    ResponseEntity<?> revertResponse = orderController.updateOrderStatus(testOrder.getId(), revertUpdate);
    
    // Verify the response
    assertEquals(HttpStatus.OK, revertResponse.getStatusCode());
    Order revertedOrder = (Order) revertResponse.getBody();
    assertEquals(OrderStatus.PREPARING, revertedOrder.getStatus());
    
    // Verify the order was updated in the database
    Order dbOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(dbOrder);
    assertEquals(OrderStatus.PREPARING, dbOrder.getStatus());
  }
  
  /**
   * Tests reverting from COMPLETED back to READY status.
   * This tests the backward transition functionality added to isValidStatusTransition.
   */
  @Test
  void testRevertOrderStatus_CompletedToReady() {
    // Update through the workflow to COMPLETED (skipping CONFIRMED for test compatibility)
    orderController.updateOrderStatus(testOrder.getId(), new StatusUpdateRequest("PREPARING"));
    orderController.updateOrderStatus(testOrder.getId(), new StatusUpdateRequest("READY"));
    orderController.updateOrderStatus(testOrder.getId(), new StatusUpdateRequest("COMPLETED"));
    
    // Verify current status is COMPLETED
    Order completedOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(completedOrder);
    assertEquals(OrderStatus.COMPLETED, completedOrder.getStatus());
    
    // Revert back to READY
    StatusUpdateRequest revertUpdate = new StatusUpdateRequest("READY");
    ResponseEntity<?> revertResponse = orderController.updateOrderStatus(testOrder.getId(), revertUpdate);
    
    // Verify the response
    assertEquals(HttpStatus.OK, revertResponse.getStatusCode());
    Order revertedOrder = (Order) revertResponse.getBody();
    assertEquals(OrderStatus.READY, revertedOrder.getStatus());
    
    // Verify the order was updated in the database
    Order dbOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(dbOrder);
    assertEquals(OrderStatus.READY, dbOrder.getStatus());
  }
  
  /**
   * Tests reverting from CANCELLED back to a previous valid status.
   * This tests the backward transition functionality added to isValidStatusTransition.
   */
  @Test
  void testRevertOrderStatus_CancelledToPending() {
    // First cancel the order
    ResponseEntity<?> cancelResponse = orderController.cancelOrder(testOrder.getId());
    assertEquals(HttpStatus.OK, cancelResponse.getStatusCode());
    
    // Verify current status is CANCELLED
    Order cancelledOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(cancelledOrder);
    assertEquals(OrderStatus.CANCELLED, cancelledOrder.getStatus());
    
    // Revert back to PENDING
    StatusUpdateRequest revertUpdate = new StatusUpdateRequest("PENDING");
    ResponseEntity<?> revertResponse = orderController.updateOrderStatus(testOrder.getId(), revertUpdate);
    
    // Verify the response
    assertEquals(HttpStatus.OK, revertResponse.getStatusCode());
    Order revertedOrder = (Order) revertResponse.getBody();
    assertEquals(OrderStatus.PENDING, revertedOrder.getStatus());
    
    // Verify the order was updated in the database
    Order dbOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(dbOrder);
    assertEquals(OrderStatus.PENDING, dbOrder.getStatus());
  }
  
  /**
   * Tests that invalid backward transitions are properly rejected.
   * For example, trying to revert from PENDING to COMPLETED is invalid.
   */
  @Test
  void testInvalidBackwardTransition() {
    // Try to update from PENDING directly to COMPLETED (invalid)
    StatusUpdateRequest invalidUpdate = new StatusUpdateRequest("COMPLETED");
    ResponseEntity<?> response = orderController.updateOrderStatus(testOrder.getId(), invalidUpdate);
    
    // Verify the response indicates an error
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertTrue(response.getBody() instanceof java.util.Map);
    @SuppressWarnings("unchecked")
    java.util.Map<String, String> responseBody = (java.util.Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"));
    assertTrue(responseBody.get("message").contains("Invalid status transition"));
    
    // Verify the order status was not changed
    Order dbOrder = orderRepository.findById(testOrder.getId()).orElse(null);
    assertNotNull(dbOrder);
    assertEquals(OrderStatus.PENDING, dbOrder.getStatus());
  }
}

