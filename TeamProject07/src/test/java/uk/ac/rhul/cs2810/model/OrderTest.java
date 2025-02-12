package uk.ac.rhul.cs2810.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.sql.Timestamp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The {@code OrderTest} class tests the {@code Order} class. It checks the expected behaviour of
 * the ID, order date, getters and setters for them.
 * 
 * Refactored changes in version 2.0: Combined redundant tests for OrderDate getters and Setters.
 * 
 * @author Albert Gurung
 * @version 2.0 : Fixed time stamp for OrderDate testing, adding context messages for Assertions
 *          failure and refactoring of @version 1.0
 */

public class OrderTest {

  private Order order;

  @BeforeEach
  void setUp() {
    order = new Order();
  }

  /**
   * Test the default constructor to check Id & OrderDate intial null values .
   */
  @Test
  void testDefaultConstructor() {
    // Test 1
    assertNull(order.getId(), "Id should be null");
    assertNull(order.getOrderDate(), "OrderDate should be null");
  }

  /**
   * Test the setter method for ID.
   */
  @Test
  void testSetId() {
    // Test 2
    Long expectedId = 7L;
    order.setId(expectedId);
    assertEquals(expectedId, order.getId());
  }

  /**
   * Test the getter & setter method for OrderDate.
   */
  @Test
  void testOrderDate() {
    // Test 3 *Uses fixed Timestamp to avoid time results differing.
    Timestamp expectedDate = Timestamp.valueOf("2025-02-07 9:00:00");
    order.setOrderDate(expectedDate);
    assertEquals(expectedDate, order.getOrderDate());
  }
}

