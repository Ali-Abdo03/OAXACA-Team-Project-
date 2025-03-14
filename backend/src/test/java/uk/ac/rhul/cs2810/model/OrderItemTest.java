package uk.ac.rhul.cs2810.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

/**
 * The {@code OrderItemTest} class tests the {@code OrderItem} class. It checks the expected
 * behaviour of the ID, quantity, price, menu item, and order relationships.
 *
 * @author Albert Gurung
 * @version 2.0
 */
class OrderItemTest {

  @Transactional
  @Test
  void testOrderItemCreation() {
    // Create a menu item
    MenuItem menuItem = new MenuItem();
    menuItem.setName("Burger");
    menuItem.setPrice(8.99);

    // Create an order item with the menu item
    OrderItem orderItem = new OrderItem(menuItem, 2);

    // Test values
    assertNotNull(orderItem, "Order item should not be null");
    assertEquals(menuItem, orderItem.getMenuItem(), "Menu item should match");
    assertEquals(2, orderItem.getQuantity(), "Quantity should be 2");
    assertEquals(8.99, orderItem.getPrice(), "Price should match menu item price");
  }

  @Test
  void testOrderItemSettersAndGetters() {
    // Create test objects
    MenuItem menuItem = new MenuItem();
    menuItem.setName("Salad");
    menuItem.setPrice(5.99);

    // Create order item
    OrderItem orderItem = new OrderItem();

    // Set values using setters
    orderItem.setMenuItem(menuItem);
    orderItem.setQuantity(3);
    orderItem.setPrice(5.99);

    Order order = new Order();
    orderItem.setOrder(order);

    // Test values using getters
    assertEquals(menuItem, orderItem.getMenuItem(), "Menu item should match");
    assertEquals(3, orderItem.getQuantity(), "Quantity should be 3");
    assertEquals(5.99, orderItem.getPrice(), "Price should be 5.99");
    assertEquals(order, orderItem.getOrder(), "Order should match");
  }

  @Test
  void testBidirectionalRelationship() {
    // Create a menu item
    MenuItem menuItem = new MenuItem();
    menuItem.setName("Pasta");
    menuItem.setPrice(12.99);

    // Create an order
    Order order = new Order();

    // Create order item
    OrderItem orderItem = new OrderItem(menuItem, 1);

    // Set up bidirectional relationship
    order.addOrderItem(orderItem);

    // Test the relationship
    assertEquals(order, orderItem.getOrder(), "Order should be set in the order item");
    assertEquals(1, order.getItems().size(), "Order should have one item");
    assertEquals(orderItem, order.getItems().get(0), "Order's item should match the order item");
  }

  @Test
  void testIdField() {
    OrderItem orderItem = new OrderItem();
    orderItem.setId(5L);

    assertEquals(5L, orderItem.getId(), "ID should be 5");
  }
}

