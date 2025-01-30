package uk.ac.rhul.cs2810;

import java.awt.MenuItem;
import java.util.ArrayList;
import java.util.List;

/**
 * The {@code MenuController} class is responsible for managing and controlling the menu system
 * within the application. It handles interactions related to menu operations, such as displaying
 * menu items, processing user selections, and managing updates to the menu.
 *
 * @author Chris Swann
 * @version 1.0
 */

public class MenuController {

  private List<MenuItem> menuItems; // List of menu items stored temp before DB integration

  /**
   * Constructs a new MenuController object with an empty menu.
   */
  public MenuController() {
    this.menuItems = new ArrayList<>();
  }

  /*
   * Adds an item to menu.
   * 
   * @param item the MenuItem to add
   */
  public void addMenuItem(MenuItem item) {
    menuItems.add(item);
    // TODO: insert into database here
  }

  /*
   * Removes item from menu.
   * 
   * @param item to be removed
   * 
   * @return true if item was removed and false if otherwise
   */
  public boolean removeMenuItem(MenuItem item) {
    boolean removed = menuItems.remove(item);
    if (removed) {
      // TODO: Delete from database here.
    }
    return removed;
  }

  /*
   * Retrieves list of all menu items.
   * 
   * @return a list of menu items.
   */
  public List<MenuItem> getMenuItems() {
    // TODO: Retrieve menu items from DB
    return new ArrayList<>(menuItems);
  }

}
