package uk.ac.rhul.cs2810;

import java.awt.MenuItem;
import java.util.ArrayList;
import java.util.List;

/**
 * The {@code MenuFilter} class is responsible for filtering menu items
 * based on specific criteria such as the item's category or price range.
 *
 * @author Emre Catalagac
 * @version 1.0
 */
public class MenuFilter {

  // Hardcoded metadata for testing purposes (since java.awt.MenuItem is limited)
  private static final List<MenuMetadata> menuMetadata = List.of(
      new MenuMetadata("Tacos", "Mains", 11.95), new MenuMetadata("Coca-Cola", "Drinks", 2.00),
      new MenuMetadata("Chips and Salsa", "Sides", 5.95));

  /**
   * Filters menu items by a specified category.
   *
   * @param menuItems List of all menu items.
   * @param category The category to filter by (e.g., "Mains", "Sides", "Drinks").
   * @return A list of menu items in that category.
   */
  public static List<MenuItem> filterCategories(List<MenuItem> menuItems, String category) {
    List<MenuItem> filteredItems = new ArrayList<>();

    for (MenuItem item : menuItems) {
      String itemName = item.getLabel();
      String itemCategory = getCategory(itemName);

      if (itemCategory.equalsIgnoreCase(category)) {
        filteredItems.add(item);
      }
    }

    return filteredItems;
  }

  /**
   * Filters menu items within a specified price range.
   *
   * @param menuItems List of all menu items.
   * @param minPrice The lowest price allowed for a menu item.
   * @param maxPrice The highest price allowed for a menu item.
   * @return A list of menu items within that price range.
   */
  public static List<MenuItem> filterPrice(List<MenuItem> menuItems, double minPrice,
      double maxPrice) {
    List<MenuItem> filteredItems = new ArrayList<>();

    for (MenuItem item : menuItems) {
      String itemName = item.getLabel();
      double itemPrice = getPrice(itemName);

      if (itemPrice >= minPrice && itemPrice <= maxPrice) {
        filteredItems.add(item);
      }
    }

    return filteredItems;
  }

  /**
   * Gets the category of a menu item based on its name.
   *
   * @param name The name of the menu item.
   * @return The category of the menu item.
   */
  private static String getCategory(String name) {
    for (MenuMetadata meta : menuMetadata) {
      if (meta.name.equalsIgnoreCase(name)) {
        return meta.category;
      }
    }
    return ""; // Default to no category
  }

  /**
   * Gets the price of a menu item based on its name.
   *
   * @param name The name of the menu item.
   * @return The price of the menu item.
   */
  private static double getPrice(String name) {
    for (MenuMetadata meta : menuMetadata) {
      if (meta.name.equalsIgnoreCase(name)) {
        return meta.price;
      }
    }
    return 0.0; // Default to no price
  }

  /**
   * Represents metadata for menu items.
   */
  private static class MenuMetadata {
    String name;
    String category;
    double price;

    MenuMetadata(String name, String category, double price) {
      this.name = name;
      this.category = category;
      this.price = price;
    }
  }
}
