package uk.ac.rhul.cs2810.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.model.MenuItem;
import uk.ac.rhul.cs2810.repository.MenuItemRepository;

/**
 * REST controller for managing menu items in a restaurant.
 * Provides operations to get, add, and delete menu items.
 */
@RestController
@RequestMapping("/menu")
@CrossOrigin(origins = "http://localhost:3000")
@Tag(name = "Menu", description = "Restaurant Menu Management API")
public class MenuController {

  @Autowired
  private MenuItemRepository menuItemRepository;

  /**
   * Retrieves all menu items.
   *
   * @return a list of all menu items
   */
  @GetMapping
  @Operation(summary = "Get all menu items", description = "Retrieves all items from the menu")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved all menu items")
  public List<MenuItem> getAllMenuItems() {
    return menuItemRepository.findAll();
  }

  /**
   * Retrieves a specific menu item by its ID.
   *
   * @param id the ID of the menu item to retrieve
   * @return the menu item, if found, or a 404 response if not found
   */
  @GetMapping("/{id}")
  @Operation(
          summary = "Get menu item by ID",
          description = "Retrieves a specific menu item using its ID"
  )
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the menu item"),
    @ApiResponse(responseCode = "404", description = "Menu item not found")
  })
  public ResponseEntity<MenuItem> getMenuItemById(
          @Parameter(description = "ID of the menu item to retrieve") @PathVariable Long id) {
    Optional<MenuItem> menuItem = menuItemRepository.findById(id);
    return menuItem.map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
  }

  /**
   * Adds a new menu item.
   *
   * @param newItem the MenuItem to be created
   * @return a ResponseEntity containing the created MenuItem
   */
  @PostMapping
  @Operation(
          summary = "Add a new menu item",
          description = "Creates a new menu item in the database"
  )
  @ApiResponse(responseCode = "201", description = "Menu item created successfully")
  public ResponseEntity<MenuItem> createMenuItem(@RequestBody MenuItem newItem) {
    try {
      newItem.setId(null); // Ensure Hibernate generates a new ID to prevent duplicate key errors
      if (newItem.getCategory() == null) {
        newItem.setCategory(MenuItem.Category.Mains); // Default category to avoid null constraint
      }
      if (newItem.getFilter() == null) {
        newItem.setFilter(""); // Default empty filter to avoid null errors

      if (newItem.getQuantity() == null) {
        newItem.setQuantity(50); 
      }
      
      }
      MenuItem savedItem = menuItemRepository.save(newItem);
      return ResponseEntity.status(HttpStatus.CREATED).body(savedItem);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
    }
  }

  /**
   * Deletes a menu item by its ID.
   *
   * @param id the ID of the menu item to delete
   * @return a ResponseEntity indicating the outcome
   */
  @DeleteMapping("/{id}")
  @Operation(
          summary = "Delete a menu item",
          description = "Removes a menu item from the database"
  )
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Menu item deleted successfully"),
    @ApiResponse(responseCode = "404", description = "Menu item not found")
  })
  public ResponseEntity<Void> deleteMenuItem(@PathVariable Long id) {
    if (!menuItemRepository.existsById(id)) {
      return ResponseEntity.notFound().build();
    }
    menuItemRepository.deleteById(id);
    return ResponseEntity.noContent().build();
  }
}