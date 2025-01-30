package uk.ac.rhul.cs2810;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.awt.MenuItem;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the {@code MenuController} class.
 */
public class MenuControllerTest {

  private MenuController menuController;
  private MenuItem testItem1;
  private MenuItem testItem2;

  /**
   * Setup method to initialize test objects before each test.
   */
  @BeforeEach
  public void setUp() {
    menuController = new MenuController();
    testItem1 = new MenuItem("Tacos");
    testItem2 = new MenuItem("Burrito");
  }

  /**
   * Test adding a menu item to the controller.
   */
  @Test
  public void testAddMenuItem() {
    menuController.addMenuItem(testItem1);
    List<MenuItem> items = menuController.getMenuItems();
    assertTrue(items.contains(testItem1), "Menu should contain the added item.");
  }

  /**
   * Test removing a menu item from the controller.
   */
  @Test
  public void testRemoveMenuItem() {
    menuController.addMenuItem(testItem1);
    boolean removed = menuController.removeMenuItem(testItem1);
    List<MenuItem> items = menuController.getMenuItems();

    assertTrue(removed, "Item should be successfully removed.");
    assertFalse(items.contains(testItem1), "Menu should no longer contain the removed item.");
  }

  /**
   * Test retrieving menu items when the menu is empty.
   */
  @Test
  public void testGetMenuItems_Empty() {
    List<MenuItem> items = menuController.getMenuItems();
    assertTrue(items.isEmpty(), "Menu should be empty initially.");
  }

  /**
   * Test retrieving menu items when multiple items are added.
   */
  @Test
  public void testGetMenuItems_Multiple() {
    menuController.addMenuItem(testItem1);
    menuController.addMenuItem(testItem2);
    List<MenuItem> items = menuController.getMenuItems();

    assertEquals(2, items.size(), "Menu should contain two items.");
    assertTrue(items.contains(testItem1), "Menu should contain testItem1.");
    assertTrue(items.contains(testItem2), "Menu should contain testItem2.");
  }
}
