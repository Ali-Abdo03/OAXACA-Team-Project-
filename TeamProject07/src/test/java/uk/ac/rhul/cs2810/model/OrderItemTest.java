package uk.ac.rhul.cs2810.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The {@code OrderItemTest} class tests the {@code OrderItem} class. It checks the expected
 * behaviour of the ID, quantity, getters and setters for them.
 *
 * @author Albert Gurung
 * @version 1.0
 */
class OrderItemTest {

  private Order testOrder;
  private MenuItem testMenuItem;
  private OrderItem orderItem;

  /**
   * Sets up orderItem object.
   */
  @BeforeEach
  void setup() {
    orderItem = new OrderItem(testOrder, testMenuItem, 1);
  }

  /**
   * Tests the constructor of the OrderItem class to checks that order, menu item and quantity
   * fields initialised correctly.
   */
  @Test
  void testConstructor() {
    // Test 1
    assertEquals(testOrder, orderItem.getOrder(), "Order should match");
    assertEquals(testMenuItem, orderItem.getMenuItem(), "MenuItem should match");
    assertEquals(1, orderItem.getQuantity(), "Quantity should match");
  }

  /**
   * Tests setting a new order.
   */
  @Test
  void testSetOrder() {
    // Test 2
    Order newOrder = new Order();
    orderItem.setOrder(newOrder);
    assertEquals(newOrder, orderItem.getOrder(), "Order should update");
  }

  /**
   * Tests setting a new menu item.
   */
  @Test
  void testSetMenuItem() {
    // Test 3
    MenuItem newMenuItem = new MenuItem();
    orderItem.setMenuItem(newMenuItem);
    assertEquals(newMenuItem, orderItem.getMenuItem(), "MenuItem should update");
  }

  /**
   * Tests updating quantity.
   */
  @Test
  void testSetQuantity() {
    // Test 4
    orderItem.setQuantity(7);
    assertEquals(7, orderItem.getQuantity(), "Quantity should update");
  }

  /**
   * Tests for setting negative quantity. If so IllegalArgument exception thrown with reason for
   * exception message.
   *
   * @throws IllegalArgumentException with message when quantity is being set a negative number.
   */
  @Test
  void testNegativeQuantity() {
    // Test 5
    OrderItem orderItem = new OrderItem();

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      orderItem.setQuantity(-1);
    });

    // Check for correct exception message.
    assertEquals("Quantity cannot be negative", exception.getMessage());

  }
}
