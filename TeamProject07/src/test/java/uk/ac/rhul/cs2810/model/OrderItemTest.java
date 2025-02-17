package uk.ac.rhul.cs2810.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

import jakarta.transaction.Transactional;

/**
 * The {@code OrderItemTest} class tests the {@code OrderItem} class. It checks the expected
 * behaviour of the ID, quantity, getters and setters for them.
 *
 * @author Albert Gurung
 * @version 1.0
 */
class OrderItemTest {

	@Transactional
	@Test
	void testOrderItemCreation() {
	    // Create a menu item
	    MenuItem menuItem = new MenuItem("Burger", MenuItem.Category.Mains, 8.99, "Tasty burger");
	    
	    // Create an empty order 
	    Order order = new Order("2024-02-14", new ArrayList<>());
	    
	    // Create order item
	    OrderItem orderItem = new OrderItem(order, menuItem, 2);  // Pass order instead of null
	    
	    // Test values
	    assertNotNull(orderItem);  // Ensure the order item is created
	    assertEquals(menuItem, orderItem.getMenuItem());  // Verify the menu item
	    assertEquals(2, orderItem.getQuantity());  // Verify the quantity
	    assertEquals(8.99, orderItem.getPrice());  // Verify the price (assuming the price is correctly calculated)
	}


	@Test
	void testOrderItemSettersAndGetters() {
	    // Create test objects
	    MenuItem menuItem = new MenuItem("Salad", MenuItem.Category.Sides, 5.99, "Fresh salad");
	    Order order = new Order("2024-02-14", new ArrayList<>());
	    
	    // Create order item
	    OrderItem orderItem = new OrderItem(order, menuItem, 1);
	    
	    // Modify order item using setters
	    orderItem.setQuantity(3);
	    orderItem.setPrice(5.99);  
	    
	    // Test modifications using getters
	    assertEquals(order, orderItem.getOrder());
	    assertEquals(3, orderItem.getQuantity()); 
	    assertEquals(5.99, orderItem.getPrice());  

	}
}
