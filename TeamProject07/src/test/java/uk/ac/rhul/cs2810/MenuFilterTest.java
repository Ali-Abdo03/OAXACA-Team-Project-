package uk.ac.rhul.cs2810;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.awt.MenuItem;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the {@code MenuFilter} class.
 */
public class MenuFilterTest {

  /**
   * Tests filtering menu items by category.
   */
    @Test
    public void testFilterCategories() {
        // Arrange
        List<MenuItem> menuItems = new ArrayList<>();
        menuItems.add(new MenuItem("Tacos"));
        menuItems.add(new MenuItem("Coca-Cola"));
        menuItems.add(new MenuItem("Chips and Salsa"));

        // Act
        List<MenuItem> mains = MenuFilter.filterCategories(menuItems, "Mains");

        // Assert
        assertEquals(1, mains.size(), "Menu should contain included items in the Mains category.");
        assertEquals("Tacos", mains.get(0).getLabel(), "The filtered item should be Tacos.");
    }

    /**
     * Tests filtering menu items by price range.
     */
    @Test
    public void testFilterPrice() {
        // Arrange
        List<MenuItem> menuItems = new ArrayList<>();
        menuItems.add(new MenuItem("Tacos"));
        menuItems.add(new MenuItem("Coca-Cola"));
        menuItems.add(new MenuItem("Chips and Salsa"));

        // Act
        List<MenuItem> affordableItems = MenuFilter.filterPrice(menuItems, 2.00, 6.00);

        // Assert
        assertEquals(2, affordableItems.size(),
            "Menu should contain included items within the price range.");
        assertEquals("Coca-Cola", affordableItems.get(0).getLabel(),
            "The first filtered item should be Coca-Cola.");
        assertEquals("Chips and Salsa", affordableItems.get(1).getLabel(),
            "The second filtered item should be Chips and Salsa.");
      }

      /**
       * Tests filtering menu items by category with an empty list.
       */
      @Test
      public void testFilterCategoriesWithEmptyList() {
        // Arrange
        List<MenuItem> menuItems = new ArrayList<>();

        // Act
        List<MenuItem> mains = MenuFilter.filterCategories(menuItems, "Mains");

        // Assert
        assertEquals(0, mains.size(), "Should return an empty list when no items match.");
      }

      /**
       * Tests filtering menu items by price range with an empty list.
       */
      @Test
      public void testFilterPriceWithEmptyList() {
        // Arrange
        List<MenuItem> menuItems = new ArrayList<>();

        // Act
        List<MenuItem> affordableItems = MenuFilter.filterPrice(menuItems, 2.00, 6.00);

        // Assert
        assertEquals(0, affordableItems.size(), "Should return an empty list when no items match.");
    }
}
