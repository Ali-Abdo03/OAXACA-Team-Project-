package uk.ac.rhul.cs2810.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

/**
 * The {@code OrderItemTest} class tests the {@code OrderItem} class. It checks the expected
 * behaviour of the ID, quantity, price, menu item, order relationships, and availability.
 *
 * @author Restaurant Management System
 * @version 2.1
 */
class OrderItemTest {

  /**
   * Tests the creation of an OrderItem. Verifies that a new OrderItem can be created with a
   * MenuItem and quantity, and that the fields are set correctly.
   */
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
    assertFalse(orderItem.isAvailabilityConfirmed(), "Availability should be false by default");
  }

  /**
   * Tests the setters and getters of OrderItem. Verifies that the setters correctly update the
   * fields and the getters return the correct values.
   */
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

  /**
   * Tests the bidirectional relationship between OrderItem and Order. Verifies that the
   * relationship is correctly set up in both directions.
   */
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

  /**
   * Tests the ID field of OrderItem. Verifies that the ID can be set and retrieved correctly.
   */
  @Test
  void testIdField() {
    OrderItem orderItem = new OrderItem();
    orderItem.setId(5L);

    assertEquals(5L, orderItem.getId(), "ID should be 5");
  }

  /**
   * Tests the availability confirmation functionality. Verifies that the availability can be set
   * and retrieved correctly.
   */
  @Test
  void testAvailabilityConfirmation() {
    OrderItem orderItem = new OrderItem();

    // Default value should be false
    assertFalse(orderItem.isAvailabilityConfirmed(), "Availability should be false by default");

    // Set to true
    orderItem.setAvailabilityConfirmed(true);
    assertTrue(orderItem.isAvailabilityConfirmed(),
        "Availability should be true after setting to true");

    // Set back to false
    orderItem.setAvailabilityConfirmed(false);
    assertFalse(orderItem.isAvailabilityConfirmed(),
        "Availability should be false after setting to false");
  }
}

