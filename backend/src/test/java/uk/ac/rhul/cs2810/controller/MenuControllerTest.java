package uk.ac.rhul.cs2810.controller;

import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.rhul.cs2810.model.MenuItem;
import uk.ac.rhul.cs2810.model.MenuItem.Category;
import uk.ac.rhul.cs2810.repository.MenuItemRepository;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MenuControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private MenuItemRepository menuItemRepository;

  /**
   * Setup method that runs before each test.
   * It clears the database to ensure tests run on a clean state.
   */
  @BeforeEach
  void setUp() {
    // Clear the database before each test to ensure clean data state
    menuItemRepository.deleteAll();
  }

  /**
   * Test for the GET /menu endpoint that fetches all menu items from the database.
   */
  @Test
  void testGetAllMenuItems() throws Exception {
    // Insert real data into the database before making the GET request
    MenuItem item1 = new MenuItem("Tacos", Category.Mains, 7.2, "Mexican tacos");
    MenuItem item2 = new MenuItem("Quesadilla", Category.Mains, 5.5, "Cheesy goodness");
    menuItemRepository.saveAll(Arrays.asList(item1, item2));

    // Perform GET request to fetch all menu items from the database
    mockMvc.perform(get("/menu"))
            .andExpect(status().isOk())  // Expect HTTP 200 OK
            .andExpect(jsonPath("$.size()").value(2))  // Expect two items in the response
            .andExpect(jsonPath("$[0].name").value("Tacos"))  // First item name
            .andExpect(jsonPath("$[1].name").value("Quesadilla"));  // Second item name
  }

  /**
   * Test for the GET /menu/{id} endpoint that fetches a single menu item by ID.
   */
  @Test
  void testGetMenuItemById() throws Exception {
    // Insert a real menu item into the database
    MenuItem item = new MenuItem("Burrito", Category.Mains, 9.5, "Stuffed burrito");
    menuItemRepository.save(item);

    // Perform GET request to fetch the menu item by ID (use the ID of the inserted item)
    mockMvc.perform(get("/menu/" + item.getId()))
            .andExpect(status().isOk())  // Expect HTTP 200 OK
            .andExpect(jsonPath("$.name").value("Burrito"))  // Check the item name
            .andExpect(jsonPath("$.category").value("Mains"));  // Check the item category
  }

  /**
   * Test for the GET /menu/{id} endpoint when an item with the given ID does not exist.
   */
  @Test
  void testGetMenuItemById_NotFound() throws Exception {
    // Perform GET request for a non-existing menu item (ID 99999)
    mockMvc.perform(get("/menu/99999"))
            .andExpect(status().isNotFound());  // Expect HTTP 404 Not Found
  }
}