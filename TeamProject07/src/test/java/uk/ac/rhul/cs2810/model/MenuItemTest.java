package uk.ac.rhul.cs2810.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MenuItemTest {
	@Test
    void testConstructorAndGetters() {
        MenuItem menuItem = new MenuItem("Taco", MenuItem.Category.MAIN, 8.99, "Spicy beef taco");

        assertEquals("Taco", menuItem.getName());
        assertEquals(MenuItem.Category.MAIN, menuItem.getCategory());
        assertEquals(8.99, menuItem.getPrice(), 0.01);
        assertEquals("Spicy beef taco", menuItem.getDescription());
    }

    @Test
    void testSetters() {
        MenuItem menuItem = new MenuItem();
        menuItem.setName("Quesadilla");
        menuItem.setCategory(MenuItem.Category.MAIN);
        menuItem.setPrice(7.50);
        menuItem.setDescription("Cheesy quesadilla with salsa");

        assertEquals("Quesadilla", menuItem.getName());
        assertEquals(MenuItem.Category.MAIN, menuItem.getCategory());
        assertEquals(7.50, menuItem.getPrice(), 0.01);
        assertEquals("Cheesy quesadilla with salsa", menuItem.getDescription());
    }

    @Test
    void testEqualsAndHashCode() {
        MenuItem item1 = new MenuItem("Burrito", MenuItem.Category.MAIN, 10.00, "Chicken burrito with rice");
        MenuItem item2 = new MenuItem("Burrito", MenuItem.Category.MAIN, 10.00, "Chicken burrito with rice");

        assertEquals(item1, item2);
        assertEquals(item1.hashCode(), item2.hashCode());
    }

    @Test
    void testToString() {
        MenuItem menuItem = new MenuItem("Taco", MenuItem.Category.MAIN, 8.99, "Spicy beef taco");
        String expected = "MenuItem{id=null, name='Taco', category=MAIN, price=8.99, description='Spicy beef taco'}";
        assertTrue(menuItem.toString().contains("Taco"));
    }
}

