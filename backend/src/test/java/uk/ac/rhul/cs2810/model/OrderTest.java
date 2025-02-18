package uk.ac.rhul.cs2810.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.ArrayList;
import java.util.List;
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

class OrderTest {

	@Test
	void testOrderCreation() {
	    // Create an empty list of OrderItems
	    List<OrderItem> items = new ArrayList<>();
	    
	    // Create a test order with no items
	    Order order = new Order("2024-02-14", items);
	    
	    // Test initial values
	    assertNotNull(order);  // Assert the order is not null
	    assertEquals("2024-02-14", order.getOrderDate());  // Assert the order date
	    assertEquals(0.0, order.getTotalPrice());  // Assert the total price is 0, since no items are added
	    assertTrue(order.getItems().isEmpty());  // Assert that the order's item list is empty
	}
 
	@Test
	void testIdField() {
		Order order = new Order();
		order.setId(2L);
		
		assertEquals(2L, order.getId());
	}
	
	@Test
	void testOrderDate() {
		Order order = new Order();
		order.setOrderDate("abcd");
		
		assertEquals("abcd", order.getOrderDate());
	}
	
	@Test
	void testTotalPrice() {
		Order order = new Order();
		order.setTotalPrice(2.50);
		
		assertEquals(2.50, order.getTotalPrice());
	}

    @Test
    void testOrderWithItems() {
        // Create a menu item
        MenuItem menuItem = new MenuItem("Pizza", MenuItem.Category.Mains, 10.99, "Delicious pizza");
        
        // Create an order
        Order order = new Order("2024-02-14", new ArrayList<>());  // Create an empty order
        
        // Create an order item and associate it with the order
        OrderItem orderItem = new OrderItem(order, menuItem, 2);  // Pass the order object here
        
        // Add the order item to the order's items list
        order.getItems().add(orderItem);

        // Test order with items
        assertNotNull(order);
        assertEquals(1, order.getItems().size());
        assertEquals(0.0, order.getTotalPrice()); // Initial price is 0 until calculated by controller
    }
}

