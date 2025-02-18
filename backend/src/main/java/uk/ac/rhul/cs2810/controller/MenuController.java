package uk.ac.rhul.cs2810.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
  @Operation(summary = "Get menu item by ID",
      description = "Retrieves a specific menu item using its ID")
  @ApiResponses(value = {
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the menu item"),
    @ApiResponse(responseCode = "404", description = "Menu item not found")
  }
  )
  public ResponseEntity<MenuItem> getMenuItemById(
      @Parameter(description = "ID of the menu item to retrieve") @PathVariable Long id) {
    Optional<MenuItem> menuItem = menuItemRepository.findById(id);
    return menuItem.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
  }
}