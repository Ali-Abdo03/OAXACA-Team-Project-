package uk.ac.rhul.cs2810.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.model.Order.OrderStatus;

/**
 * The {@code OrderTest} class tests the {@code Order} class. It checks the expected behaviour of
 * the ID, order date, status, table number, total price, and items management.
 * 
 * @author Albert Gurung
 * @version 3.0
 */
class OrderTest {

  @Test
  void testOrderCreation() {
    // Create a test order with default constructor
    Order order = new Order();

    // Test initial values
    assertNotNull(order, "Order should not be null");
    assertNotNull(order.getOrderDate(), "Order date should not be null");
    assertEquals(OrderStatus.PENDING, order.getStatus(), "Initial status should be PENDING");
    assertEquals(0.0, order.getTotalPrice(), "Initial total price should be 0");
    assertNotNull(order.getItems(), "Items list should not be null");
    assertTrue(order.getItems().isEmpty(), "Items list should be empty");
  }
 
  @Test
  void testIdField() {
    Order order = new Order();
    order.setId(2L);

    assertEquals(2L, order.getId(), "ID should be 2");
  }

  @Test
  void testOrderDate() {
    Order order = new Order();
    order.setOrderDate("2024-02-14");

    assertEquals("2024-02-14", order.getOrderDate(), "Order date should match");
  }

  @Test
  void testStatus() {
    Order order = new Order();
    order.setStatus(OrderStatus.PREPARING);

    assertEquals(OrderStatus.PREPARING, order.getStatus(), "Status should be PREPARING");
  }

  @Test
  void testTableNumber() {
    Order order = new Order();
    order.setTableNumber(5);

    assertEquals(5, order.getTableNumber(), "Table number should be 5");
  }

  @Test
  void testTotalPrice() {
    Order order = new Order();
    order.setTotalPrice(25.50);

    assertEquals(25.50, order.getTotalPrice(), "Total price should be 25.50");
  }

    @Test
  void testAddAndRemoveOrderItem() {
        // Create a menu item
    MenuItem menuItem = new MenuItem();
    menuItem.setName("Pizza");
    menuItem.setPrice(10.99);
        
        // Create an order
    Order order = new Order();
        
    // Create an order item
    OrderItem orderItem = new OrderItem(menuItem, 2);
        
    // Add the order item to the order
    order.addOrderItem(orderItem);

    // Test order with item
    assertEquals(1, order.getItems().size(), "Order should have one item");
    assertEquals(orderItem, order.getItems().get(0), "Order's item should match");
    assertEquals(order, orderItem.getOrder(), "Order item should reference the order");

    // Remove the order item
    order.removeOrderItem(orderItem);

    // Test order after removal
    assertTrue(order.getItems().isEmpty(), "Order should have no items");
    assertEquals(null, orderItem.getOrder(), "Order item should not reference any order");
  }

  @Test
  void testOrderWithMultipleItems() {
    // Create menu items
    MenuItem pizza = new MenuItem();
    pizza.setName("Pizza");
    pizza.setPrice(10.99);

    MenuItem salad = new MenuItem();
    salad.setName("Salad");
    salad.setPrice(5.99);

    // Create an order
    Order order = new Order();

    // Create order items
    OrderItem pizzaItem = new OrderItem(pizza, 1);
    OrderItem saladItem = new OrderItem(salad, 2);

    // Add items to order
    order.addOrderItem(pizzaItem);
    order.addOrderItem(saladItem);

    // Test order with multiple items
    assertEquals(2, order.getItems().size(), "Order should have two items");
    assertTrue(order.getItems().contains(pizzaItem), "Order should contain pizza item");
    assertTrue(order.getItems().contains(saladItem), "Order should contain salad item");
  }

  @Test
  void testOrderConstructorWithDate() {
    // Create an order with a specific date
    Order order = new Order("2024-03-15");

    // Test values
    assertEquals("2024-03-15", order.getOrderDate(), "Order date should match");

    // Set the status since the constructor doesn't initialize it
    order.setStatus(OrderStatus.PENDING);

    assertEquals(OrderStatus.PENDING, order.getStatus(), "Status should be PENDING");
    assertEquals(0.0, order.getTotalPrice(), "Total price should be 0");
    assertTrue(order.getItems().isEmpty(), "Items list should be empty");
  }

  @Test
  void testOrderConstructorWithDateAndItems() {
    // Create menu item
    MenuItem burger = new MenuItem();
    burger.setName("Burger");
    burger.setPrice(8.99);

    // Create order item
    OrderItem burgerItem = new OrderItem(burger, 1);

    // Create list of items
    List<OrderItem> items = new ArrayList<>();
    items.add(burgerItem);

    // Create order with date and items
    Order order = new Order("2024-03-15", items);

    // Set the status since the constructor doesn't initialize it
    order.setStatus(OrderStatus.PENDING);

    // Test values
    assertEquals("2024-03-15", order.getOrderDate(), "Order date should match");
    assertEquals(1, order.getItems().size(), "Order should have one item");
    assertEquals(burgerItem, order.getItems().get(0), "Order's item should match");
    assertEquals(0.0, order.getTotalPrice(), "Total price should be 0 until calculated");
    assertEquals(OrderStatus.PENDING, order.getStatus(), "Status should be PENDING");
    }
}

