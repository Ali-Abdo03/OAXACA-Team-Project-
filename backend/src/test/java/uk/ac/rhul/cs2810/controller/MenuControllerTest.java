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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MenuControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private MenuItemRepository menuItemRepository;

  @BeforeEach
  void setUp() {
    menuItemRepository.deleteAll();
  }

  @Test
  void testGetAllMenuItems() throws Exception {
    MenuItem item1 = new MenuItem("Tacos al Pastor", Category.Mains, 8.5, "Traditional Mexican tacos with marinated pork", 50,"image.png");
    MenuItem item2 = new MenuItem("Quesadilla", Category.Mains, 6.0, "Cheesy grilled tortilla with fillings", 50, "image.jpg");
    menuItemRepository.saveAll(Arrays.asList(item1, item2));

    mockMvc.perform(get("/menu"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(2))
            .andExpect(jsonPath("$[0].name").value("Tacos al Pastor"))
            .andExpect(jsonPath("$[1].name").value("Quesadilla"))
            .andExpect(jsonPath("$[1].quantity").value("50"))
            .andExpect(jsonPath("$[0].imageUrl").value ("image.png"))
            .andExpect(jsonPath("$[1].imageUrl").value ("image.jpg"));
  }

  @Test
  void testGetAllMenuItems_Empty() throws Exception {
    mockMvc.perform(get("/menu"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(0));  // Should return an empty list
  }

  @Test
  void testGetMenuItemById() throws Exception {
    MenuItem item = new MenuItem("Burrito de Carne Asada", Category.Mains, 10.0, "Large flour tortilla filled with grilled steak", 50,"image1.jpg");
    item = menuItemRepository.save(item);

    mockMvc.perform(get("/menu/" + item.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Burrito de Carne Asada"))
            .andExpect(jsonPath("$.category").value("Mains"))
            .andExpect(jsonPath("$.quantity").value("50"))
            .andExpect(jsonPath("$.imageUrl").value("image1.jpg"));

  }

  @Test
  void testGetMenuItemById_NotFound() throws Exception {
    mockMvc.perform(get("/menu/99999"))
            .andExpect(status().isNotFound());
  }

  @Test
  void testAddMenuItem() throws Exception {
    mockMvc.perform(post("/menu")
                    .contentType(APPLICATION_JSON)
                    .content("{\"name\": \"Enchiladas Verdes\", \"category\": \"Mains\", \"price\": 11.5, \"description\": \"Corn tortillas rolled with chicken and green sauce\", \"filter\": \"Gluten-Free\",\"quantity\": 50, \"imageUrl\": \"image.jpg\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Enchiladas Verdes"))
            .andExpect(jsonPath("$.category").value("Mains"))
            .andExpect(jsonPath("$.price").value(11.5))
            .andExpect(jsonPath("$.quantity").value(50))
            .andExpect(jsonPath("$.imageUrl").value("image.jpg"));

  }

  @Test
  void testAddMenuItem_BadRequest() throws Exception {
    mockMvc.perform(post("/menu")
                    .contentType(APPLICATION_JSON)
                    .content("{}")) // Empty request body
            .andExpect(status().isInternalServerError());
  }

  @Test
  void testDeleteMenuItem() throws Exception {
    MenuItem item = new MenuItem("Churros", Category.Sides, 5.0, "Mexican fried dough pastries with cinnamon sugar",50,"image.jpg");
    item = menuItemRepository.save(item);

    mockMvc.perform(delete("/menu/" + item.getId()))
            .andExpect(status().isNoContent());

    mockMvc.perform(get("/menu/" + item.getId()))
            .andExpect(status().isNotFound());
  }

  @Test
  void testDeleteMenuItem_NotFound() throws Exception {
    mockMvc.perform(delete("/menu/99999"))
            .andExpect(status().isNotFound());
  }

  /**
   * Tests updating menu item fields to ensure specific fields are updated 
   * while unchanged fields remain the same (not null).
   *
   * @throws Exception if update for menu item fields doesn't work 
   */
  @Test
    void testUpdateMenuItemFields() throws Exception {
        // Created and saved intial menu item
        MenuItem menuItem = new MenuItem("Taco", Category.Mains, 7.0, "Taco", 50, "taco.jpg");
        menuItem = menuItemRepository.save(menuItem);

        //manual updating fields
        String updateJson = "{\"name\": \"Taco Tuesday\", \"price\": 2.5, \"quantity\": 49}";
        mockMvc.perform(patch("/menu/" + menuItem.getId())
                        .contentType(APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(menuItem.getId()))
                .andExpect(jsonPath("$.name").value("Taco Tuesday"))
                .andExpect(jsonPath("$.price").value(2.5))
                .andExpect(jsonPath("$.quantity").value(49))
                .andExpect(jsonPath("$.description").value("Taco")) 
                .andExpect(jsonPath("$.category").value("Mains")) 
                .andExpect(jsonPath("$.imageUrl").value("taco.jpg")); 
    }
}
