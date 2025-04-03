package uk.ac.rhul.cs2810.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MenuItemTest {
  @Test
  void testConstructorAndGetters() {
    MenuItem menuItem = new MenuItem("Taco", MenuItem.Category.Mains, 8.99, "Spicy beef taco",50,"image.jpg");

      assertEquals("Taco", menuItem.getName());
      assertEquals(MenuItem.Category.Mains, menuItem.getCategory());
      assertEquals(8.99, menuItem.getPrice(), 0.01);
      assertEquals("Spicy beef taco", menuItem.getDescription());
      assertEquals(50, menuItem.getQuantity());
      assertEquals("image.jpg", menuItem.getImageUrl());
  }

  @Test
  void testSetters() {
      MenuItem menuItem = new MenuItem();
      menuItem.setName("Quesadilla");
      menuItem.setCategory(MenuItem.Category.Mains);
      menuItem.setPrice(7.50);
      menuItem.setDescription("Cheesy quesadilla with salsa");
      menuItem.setQuantity(50);
      menuItem.setImageUrl("image.jpg");

      assertEquals("Quesadilla", menuItem.getName());
      assertEquals(MenuItem.Category.Mains, menuItem.getCategory());
      assertEquals(7.50, menuItem.getPrice(), 0.01);
      assertEquals("Cheesy quesadilla with salsa", menuItem.getDescription());
      assertEquals(50, menuItem.getQuantity());
      assertEquals("image.jpg", menuItem.getImageUrl());
  }

  @Test
   void testEqualsAndHashCode() {
      MenuItem item1 = new MenuItem("Burrito", MenuItem.Category.Mains, 10.00, "Chicken burrito with rice",50,"image.jpg");
      MenuItem item2 = new MenuItem("Burrito", MenuItem.Category.Mains, 10.00, "Chicken burrito with rice",50,"image.jpg");

      assertEquals(item1, item2);
      assertEquals(item1.hashCode(), item2.hashCode());
  }

  @Test
  void testToString() {
      MenuItem menuItem = new MenuItem("Taco", MenuItem.Category.Mains, 8.99, "Spicy beef taco",50,"image.jpg");
      assertTrue(menuItem.toString().contains("Taco"));
      assertTrue(menuItem.toString().contains("image.jpg"));

  }

  @Test
  void testAddStockQuantity() {
    MenuItem menuItem = new MenuItem();
    menuItem.setQuantity(1);
    menuItem.addStockQuantity(10);
    assertEquals(11, menuItem.getQuantity());
  }

  @Test
  void testDecreaseStockQuantity() {
    MenuItem menuItem = new MenuItem();
    menuItem.setQuantity(5);
    menuItem.decreaseStockQuantity(3);
    assertEquals(2, menuItem.getQuantity());
    IllegalArgumentException Exception = assertThrows(IllegalArgumentException.class, ()-> { menuItem.decreaseStockQuantity(10);
    });
    assertEquals("Stock's not available",Exception.getMessage(), "Exception message should be 'Stock's not available'");
  }
}