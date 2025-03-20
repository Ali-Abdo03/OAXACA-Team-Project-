package uk.ac.rhul.cs2810.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.rhul.cs2810.dto.ItemAvailabilityRequest;
import uk.ac.rhul.cs2810.dto.OrderConfirmationRequest;
import uk.ac.rhul.cs2810.model.MenuItem;
import uk.ac.rhul.cs2810.model.MenuItem.Category;
import uk.ac.rhul.cs2810.model.Order;
import uk.ac.rhul.cs2810.model.Order.OrderStatus;
import uk.ac.rhul.cs2810.model.OrderItem;
import uk.ac.rhul.cs2810.repository.MenuItemRepository;
import uk.ac.rhul.cs2810.repository.OrderItemRepository;
import uk.ac.rhul.cs2810.repository.OrderRepository;

/**
 * Integration tests for KitchenController. Tests all functionality related to kitchen staff
 * operations.
 *
 * @author Restaurant Management System
 * @version 1.0
 */
@SpringBootTest
@AutoConfigureTestDatabase
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@Transactional
public class KitchenControllerTest {
  /** The order repository. */
  @Autowired
  private OrderRepository orderRepository;

  /** The order item repository. */
  @Autowired
  private OrderItemRepository orderItemRepository;

  /** The menu item repository. */
  @Autowired
  private MenuItemRepository menuItemRepository;

  /** The kitchen controller. */
  @Autowired
  private KitchenController kitchenController;

  /** Test order for pending status. */
  private Order pendingOrder;

  /** Test order for preparing status. */
  private Order preparingOrder;

  /** Test menu items. */
  private MenuItem burger;
  private MenuItem fries;
  private MenuItem drink;

  /**
   * Sets up test data before each test. Creates menu items, orders, and order items.
   */
  @BeforeEach
  void setUp() {
    // Clear repositories
    orderRepository.deleteAll();
    orderItemRepository.deleteAll();
    menuItemRepository.deleteAll();

    // Create menu items
    burger = new MenuItem();
    burger.setName("Burger");
    burger.setPrice(9.99);
    burger.setCategory(Category.Mains);
    burger.setDescription("Delicious burger");
    burger = menuItemRepository.save(burger);

    fries = new MenuItem();
    fries.setName("Fries");
    fries.setPrice(3.99);
    fries.setCategory(Category.Sides);
    fries.setDescription("Crispy fries");
    fries = menuItemRepository.save(fries);

    drink = new MenuItem();
    drink.setName("Soda");
    drink.setPrice(1.99);
    drink.setCategory(Category.Drinks);
    drink.setDescription("Refreshing soda");
    drink = menuItemRepository.save(drink);

    // Create a pending order
    pendingOrder = new Order();
    pendingOrder.setOrderDate(LocalDateTime.now().toString());
    pendingOrder.setTableNumber(5);
    pendingOrder.setStatus(OrderStatus.PENDING);
    pendingOrder = orderRepository.save(pendingOrder);

    // Add items to pending order
    OrderItem burgerItem = new OrderItem();
    burgerItem.setMenuItem(burger);
    burgerItem.setQuantity(1);
    burgerItem.setPrice(burger.getPrice());
    burgerItem.setOrder(pendingOrder);
    burgerItem = orderItemRepository.save(burgerItem);

    OrderItem friesItem = new OrderItem();
    friesItem.setMenuItem(fries);
    friesItem.setQuantity(1);
    friesItem.setPrice(fries.getPrice());
    friesItem.setOrder(pendingOrder);
    friesItem = orderItemRepository.save(friesItem);

    // Update order with items
    List<OrderItem> pendingItems = new ArrayList<>();
    pendingItems.add(burgerItem);
    pendingItems.add(friesItem);
    pendingOrder.setItems(pendingItems);
    pendingOrder.setTotalPrice(burger.getPrice() + fries.getPrice());
    pendingOrder = orderRepository.save(pendingOrder);

    // Create a preparing order (simulating a confirmed order)
    preparingOrder = new Order();
    preparingOrder.setOrderDate(LocalDateTime.now().toString());
    preparingOrder.setTableNumber(7);
    preparingOrder.setStatus(OrderStatus.PREPARING);
    preparingOrder.setConfirmedTime(LocalDateTime.now().toString());
    preparingOrder = orderRepository.save(preparingOrder);

    // Add items to preparing order
    OrderItem drinkItem = new OrderItem();
    drinkItem.setMenuItem(drink);
    drinkItem.setQuantity(2);
    drinkItem.setPrice(drink.getPrice());
    drinkItem.setOrder(preparingOrder);
    drinkItem.setAvailabilityConfirmed(true);
    drinkItem = orderItemRepository.save(drinkItem);

    // Update order with items
    List<OrderItem> preparingItems = new ArrayList<>();
    preparingItems.add(drinkItem);
    preparingOrder.setItems(preparingItems);
    preparingOrder.setTotalPrice(drink.getPrice() * 2);
    preparingOrder = orderRepository.save(preparingOrder);
  }

  /**
   * Tests getting pending orders. Verifies that the controller returns all orders with PENDING
   * status.
   */
  @Test
  void testGetPendingOrders() {
    // Get pending orders
    List<Order> pendingOrders = kitchenController.getPendingOrders();

    // Verify the response
    assertNotNull(pendingOrders, "Pending orders should not be null");
    assertEquals(1, pendingOrders.size(), "Should return 1 pending order");
    assertEquals(pendingOrder.getId(), pendingOrders.get(0).getId(),
        "Should return the correct pending order");
    assertEquals(OrderStatus.PENDING, pendingOrders.get(0).getStatus(),
        "Order status should be PENDING");
    assertEquals(2, pendingOrders.get(0).getItems().size(), "Order should have 2 items");
  }

  /**
   * Tests getting confirmed orders. Verifies that the controller returns all orders with PREPARING
   * status (our workaround for CONFIRMED).
   */
  @Test
  void testGetConfirmedOrders() {
    // Get confirmed orders
    List<Order> confirmedOrders = kitchenController.getConfirmedOrders();

    // Verify the response
    assertNotNull(confirmedOrders, "Confirmed orders should not be null");
    assertEquals(1, confirmedOrders.size(), "Should return 1 confirmed order");
    assertEquals(preparingOrder.getId(), confirmedOrders.get(0).getId(),
        "Should return the correct confirmed order");
    assertEquals(OrderStatus.PREPARING, confirmedOrders.get(0).getStatus(),
        "Order status should be PREPARING");
    assertEquals(1, confirmedOrders.get(0).getItems().size(), "Order should have 1 item");
  }

  /**
   * Tests updating item availability. Verifies that the controller correctly updates the
   * availability of an order item.
   */
  @Test
  void testUpdateItemAvailability() {
    // Get the first item from the pending order
    OrderItem item = pendingOrder.getItems().get(0);
    assertFalse(item.isAvailabilityConfirmed(), "Item should not be confirmed initially");

    // Create request to update availability
    ItemAvailabilityRequest request = new ItemAvailabilityRequest(item.getId(), true);

    // Update item availability
    ResponseEntity<?> response = kitchenController.updateItemAvailability(request);

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode(), "Response status should be OK");
    OrderItem updatedItem = (OrderItem) response.getBody();
    assertNotNull(updatedItem, "Updated item should not be null");
    assertTrue(updatedItem.isAvailabilityConfirmed(), "Item should be confirmed after update");

    // Verify the item was updated in the database
    OrderItem dbItem = orderItemRepository.findById(item.getId()).orElse(null);
    assertNotNull(dbItem, "Item should exist in the database");
    assertTrue(dbItem.isAvailabilityConfirmed(), "Item should be confirmed in the database");
  }

  /**
   * Tests updating item availability with a non-existent item ID. Verifies that the controller
   * returns a NOT_FOUND response.
   */
  @Test
  void testUpdateItemAvailability_ItemNotFound() {
    // Create request with non-existent item ID
    ItemAvailabilityRequest request = new ItemAvailabilityRequest(999L, true);

    // Update item availability
    ResponseEntity<?> response = kitchenController.updateItemAvailability(request);

    // Verify the response
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode(),
        "Response status should be NOT_FOUND");
    assertTrue(response.getBody() instanceof Map, "Response body should be a Map");
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"), "Response should contain a message");
    assertTrue(responseBody.get("message").contains("Order item not found"),
        "Message should indicate item not found");
  }

  /**
   * Tests confirming an order with all items available. Verifies that the controller correctly
   * updates the order status and items.
   */
  @Test
  void testConfirmOrder_AllItemsAvailable() {
    // Mark all items as available
    List<ItemAvailabilityRequest> itemAvailabilities = new ArrayList<>();
    for (OrderItem item : pendingOrder.getItems()) {
      itemAvailabilities.add(new ItemAvailabilityRequest(item.getId(), true));
    }

    // Create confirmation request
    OrderConfirmationRequest request =
        new OrderConfirmationRequest(pendingOrder.getId(), itemAvailabilities);

    // Confirm order
    ResponseEntity<?> response = kitchenController.confirmOrder(request);

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode(), "Response status should be OK");
    Order confirmedOrder = (Order) response.getBody();
    assertNotNull(confirmedOrder, "Confirmed order should not be null");
    assertEquals(OrderStatus.PREPARING, confirmedOrder.getStatus(),
        "Order status should be PREPARING (our workaround for CONFIRMED)");
    assertNotNull(confirmedOrder.getConfirmedTime(), "Confirmed time should be set");
    assertEquals(2, confirmedOrder.getItems().size(), "Order should still have 2 items");
    assertEquals(pendingOrder.getTotalPrice(), confirmedOrder.getTotalPrice(),
        "Total price should remain the same");

    // Verify the order was updated in the database
    Order dbOrder = orderRepository.findById(pendingOrder.getId()).orElse(null);
    assertNotNull(dbOrder, "Order should exist in the database");
    assertEquals(OrderStatus.PREPARING, dbOrder.getStatus(),
        "Order status should be PREPARING in the database");
    assertNotNull(dbOrder.getConfirmedTime(), "Confirmed time should be set in the database");
  }

  /**
   * Tests confirming an order with some items unavailable. Verifies that the controller removes
   * unavailable items and adjusts the total price.
   */
  @Test
  void testConfirmOrder_SomeItemsUnavailable() {
    // Mark only the first item as available
    List<ItemAvailabilityRequest> itemAvailabilities = new ArrayList<>();
    OrderItem availableItem = pendingOrder.getItems().get(0);
    OrderItem unavailableItem = pendingOrder.getItems().get(1);
    itemAvailabilities.add(new ItemAvailabilityRequest(availableItem.getId(), true));
    itemAvailabilities.add(new ItemAvailabilityRequest(unavailableItem.getId(), false));

    // Create confirmation request
    OrderConfirmationRequest request =
        new OrderConfirmationRequest(pendingOrder.getId(), itemAvailabilities);

    // Confirm order
    ResponseEntity<?> response = kitchenController.confirmOrder(request);

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode(), "Response status should be OK");
    Order confirmedOrder = (Order) response.getBody();
    assertNotNull(confirmedOrder, "Confirmed order should not be null");
    assertEquals(OrderStatus.PREPARING, confirmedOrder.getStatus(),
        "Order status should be PREPARING (our workaround for CONFIRMED)");
    assertNotNull(confirmedOrder.getConfirmedTime(), "Confirmed time should be set");
    assertEquals(1, confirmedOrder.getItems().size(),
        "Order should have 1 item after removing unavailable item");
    assertEquals(availableItem.getPrice(), confirmedOrder.getTotalPrice(),
        "Total price should be adjusted to only include available items");

    // Verify the order was updated in the database
    Order dbOrder = orderRepository.findById(pendingOrder.getId()).orElse(null);
    assertNotNull(dbOrder, "Order should exist in the database");
    assertEquals(OrderStatus.PREPARING, dbOrder.getStatus(),
        "Order status should be PREPARING in the database");
    assertEquals(1, dbOrder.getItems().size(), "Order should have 1 item in the database");
    assertEquals(availableItem.getPrice(), dbOrder.getTotalPrice(),
        "Total price should be adjusted in the database");

    // Verify the unavailable item was removed from the database
    Optional<OrderItem> deletedItem = orderItemRepository.findById(unavailableItem.getId());
    assertFalse(deletedItem.isPresent(), "Unavailable item should be deleted from the database");
  }

  /**
   * Tests confirming an order with a non-existent order ID. Verifies that the controller returns a
   * NOT_FOUND response.
   */
  @Test
  void testConfirmOrder_OrderNotFound() {
    // Create confirmation request with non-existent order ID
    OrderConfirmationRequest request = new OrderConfirmationRequest(999L, new ArrayList<>());

    // Confirm order
    ResponseEntity<?> response = kitchenController.confirmOrder(request);

    // Verify the response
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode(),
        "Response status should be NOT_FOUND");
    assertTrue(response.getBody() instanceof Map, "Response body should be a Map");
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"), "Response should contain a message");
    assertTrue(responseBody.get("message").contains("Order not found"),
        "Message should indicate order not found");
  }

  /**
   * Tests confirming an order that is not in PENDING status. Verifies that the controller returns a
   * BAD_REQUEST response.
   */
  @Test
  void testConfirmOrder_NotPendingOrder() {
    // Create confirmation request with a PREPARING order
    OrderConfirmationRequest request =
        new OrderConfirmationRequest(preparingOrder.getId(), new ArrayList<>());

    // Confirm order
    ResponseEntity<?> response = kitchenController.confirmOrder(request);

    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode(),
        "Response status should be BAD_REQUEST");
    assertTrue(response.getBody() instanceof Map, "Response body should be a Map");
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"), "Response should contain a message");
    assertTrue(responseBody.get("message").contains("Only PENDING orders can be confirmed"),
        "Message should indicate only PENDING orders can be confirmed");
  }

  /**
   * Tests starting preparation of a confirmed order. Verifies that the controller correctly updates
   * the order status.
   */
  @Test
  void testStartPreparingOrder() {
    // Start preparing the order
    ResponseEntity<?> response = kitchenController.startPreparingOrder(preparingOrder.getId());

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode(), "Response status should be OK");
    Order updatedOrder = (Order) response.getBody();
    assertNotNull(updatedOrder, "Updated order should not be null");
    assertEquals(OrderStatus.READY, updatedOrder.getStatus(), "Order status should be READY");

    // Verify the order was updated in the database
    Order dbOrder = orderRepository.findById(preparingOrder.getId()).orElse(null);
    assertNotNull(dbOrder, "Order should exist in the database");
    assertEquals(OrderStatus.READY, dbOrder.getStatus(),
        "Order status should be READY in the database");
  }

  /**
   * Tests starting preparation of a non-existent order. Verifies that the controller returns a
   * NOT_FOUND response.
   */
  @Test
  void testStartPreparingOrder_OrderNotFound() {
    // Start preparing a non-existent order
    ResponseEntity<?> response = kitchenController.startPreparingOrder(999L);

    // Verify the response
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode(),
        "Response status should be NOT_FOUND");
    assertTrue(response.getBody() instanceof Map, "Response body should be a Map");
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"), "Response should contain a message");
    assertTrue(responseBody.get("message").contains("Order not found"),
        "Message should indicate order not found");
  }

  /**
   * Tests starting preparation of an order that is not in PREPARING status. Verifies that the
   * controller returns a BAD_REQUEST response.
   */
  @Test
  void testStartPreparingOrder_NotPreparingOrder() {
    // Start preparing a PENDING order
    ResponseEntity<?> response = kitchenController.startPreparingOrder(pendingOrder.getId());

    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode(),
        "Response status should be BAD_REQUEST");
    assertTrue(response.getBody() instanceof Map, "Response body should be a Map");
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"), "Response should contain a message");
    assertTrue(responseBody.get("message").contains("Only CONFIRMED orders can be prepared"),
        "Message should indicate only CONFIRMED orders can be prepared");
  }

  /**
   * Tests confirming an order with all items unavailable. Verifies that the controller still
   * processes the order but removes all items.
   */
  @Test
  void testConfirmOrder_AllItemsUnavailable() {
    // Mark all items as unavailable
    List<ItemAvailabilityRequest> itemAvailabilities = new ArrayList<>();
    for (OrderItem item : pendingOrder.getItems()) {
      itemAvailabilities.add(new ItemAvailabilityRequest(item.getId(), false));
    }

    // Create confirmation request
    OrderConfirmationRequest request =
        new OrderConfirmationRequest(pendingOrder.getId(), itemAvailabilities);

    // Confirm order
    ResponseEntity<?> response = kitchenController.confirmOrder(request);

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode(), "Response status should be OK");
    Order confirmedOrder = (Order) response.getBody();
    assertNotNull(confirmedOrder, "Confirmed order should not be null");
    assertEquals(OrderStatus.PREPARING, confirmedOrder.getStatus(),
        "Order status should be PREPARING (our workaround for CONFIRMED)");
    assertNotNull(confirmedOrder.getConfirmedTime(), "Confirmed time should be set");
    assertEquals(0, confirmedOrder.getItems().size(),
        "Order should have 0 items after removing all unavailable items");
    assertEquals(0.0, confirmedOrder.getTotalPrice(),
        "Total price should be 0 when all items are unavailable");

    // Verify the order was updated in the database
    Order dbOrder = orderRepository.findById(pendingOrder.getId()).orElse(null);
    assertNotNull(dbOrder, "Order should exist in the database");
    assertEquals(OrderStatus.PREPARING, dbOrder.getStatus(),
        "Order status should be PREPARING in the database");
    assertEquals(0, dbOrder.getItems().size(), "Order should have 0 items in the database");
    assertEquals(0.0, dbOrder.getTotalPrice(), "Total price should be 0 in the database");
  }

  /**
   * Tests confirming an order with no item availability information. Verifies that the controller
   * processes the order without changing item availability.
   */
  @Test
  void testConfirmOrder_NoItemAvailabilities() {
    // Create confirmation request with no item availabilities
    OrderConfirmationRequest request = new OrderConfirmationRequest(pendingOrder.getId(), null);

    // Confirm order
    ResponseEntity<?> response = kitchenController.confirmOrder(request);

    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode(), "Response status should be OK");
    Order confirmedOrder = (Order) response.getBody();
    assertNotNull(confirmedOrder, "Confirmed order should not be null");
    assertEquals(OrderStatus.PREPARING, confirmedOrder.getStatus(),
        "Order status should be PREPARING (our workaround for CONFIRMED)");
    assertNotNull(confirmedOrder.getConfirmedTime(), "Confirmed time should be set");

    // Since no items were marked as available, all should be removed
    assertEquals(0, confirmedOrder.getItems().size(),
        "Order should have 0 items since none were confirmed as available");
    assertEquals(0.0, confirmedOrder.getTotalPrice(),
        "Total price should be 0 when no items are confirmed as available");
  }
  /**
   * Tests notifying a waiter about a ready order.
   * Verifies that the controller returns a success response for a valid READY order.
   */
  @Test
  void testNotifyWaiter_Success() {
    // First, create and save a READY order
    Order readyOrder = new Order();
    readyOrder.setOrderDate(LocalDateTime.now().toString());
    readyOrder.setTableNumber(10);
    readyOrder.setStatus(OrderStatus.READY);
    readyOrder = orderRepository.save(readyOrder);
    
    // Call the notifyWaiter method
    ResponseEntity<?> response = kitchenController.notifyWaiter(readyOrder.getId());
    
    // Verify the response
    assertEquals(HttpStatus.OK, response.getStatusCode(), "Response status should be OK");
    assertTrue(response.getBody() instanceof Map, "Response body should be a Map");
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"), "Response should contain a message");
    assertTrue(responseBody.get("message").contains("Waiter notified successfully"), 
        "Message should indicate successful notification");
  }
  
  /**
   * Tests notifying a waiter about a non-existent order.
   * Verifies that the controller returns a NOT_FOUND response.
   */
  @Test
  void testNotifyWaiter_OrderNotFound() {
    // Call the notifyWaiter method with a non-existent order ID
    ResponseEntity<?> response = kitchenController.notifyWaiter(999L);
    
    // Verify the response
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode(), "Response status should be NOT_FOUND");
    assertTrue(response.getBody() instanceof Map, "Response body should be a Map");
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"), "Response should contain a message");
    assertTrue(responseBody.get("message").contains("Order not found"), 
        "Message should indicate order not found");
  }
  
  /**
   * Tests notifying a waiter about an order that is not in READY status.
   * Verifies that the controller returns a BAD_REQUEST response.
   */
  @Test
  void testNotifyWaiter_InvalidStatus() {
    // Create and save a PENDING order (not READY)
    Order pendingOrder = new Order();
    pendingOrder.setOrderDate(LocalDateTime.now().toString());
    pendingOrder.setTableNumber(11);
    pendingOrder.setStatus(OrderStatus.PENDING);
    pendingOrder = orderRepository.save(pendingOrder);
    
    // Call the notifyWaiter method
    ResponseEntity<?> response = kitchenController.notifyWaiter(pendingOrder.getId());
    
    // Verify the response
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode(), "Response status should be BAD_REQUEST");
    assertTrue(response.getBody() instanceof Map, "Response body should be a Map");
    @SuppressWarnings("unchecked")
    Map<String, String> responseBody = (Map<String, String>) response.getBody();
    assertTrue(responseBody.containsKey("message"), "Response should contain a message");
    assertTrue(responseBody.get("message").contains("Only READY orders can be notified"), 
        "Message should indicate invalid status");
  }
}
