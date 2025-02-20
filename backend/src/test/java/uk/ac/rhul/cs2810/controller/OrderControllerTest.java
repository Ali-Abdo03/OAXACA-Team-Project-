package uk.ac.rhul.cs2810.controller;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import uk.ac.rhul.cs2810.model.MenuItem;
import uk.ac.rhul.cs2810.model.Order;
import uk.ac.rhul.cs2810.model.OrderItem;
import uk.ac.rhul.cs2810.repository.MenuItemRepository;
import uk.ac.rhul.cs2810.repository.OrderRepository;

@SpringBootTest
@AutoConfigureTestDatabase
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class OrderControllerTest {

  @Autowired
  private OrderRepository orderRepository;

  @Autowired
  private MenuItemRepository menuItemRepository;
    
  @Autowired
  private OrderController orderController;

  private Order testOrder;
  private MenuItem testMenuItem;

  @BeforeEach
  void setUp() {
    // Create and save a menu item first
    testMenuItem = new MenuItem("Test Item", MenuItem.Category.Mains, 10.99, "Test Description");
    testMenuItem = menuItemRepository.save(testMenuItem);
        
    // Create the order
    testOrder = new Order();
    testOrder.setOrderDate("2024-02-14");
        
    // Create order item with saved menu item
    OrderItem orderItem = new OrderItem();
    orderItem.setMenuItem(testMenuItem);
    orderItem.setQuantity(2);
    orderItem.setPrice(testMenuItem.getPrice());
    orderItem.setOrder(testOrder);
        
    // Set up order's items
    List<OrderItem> items = new ArrayList<>();
    items.add(orderItem);
    testOrder.setItems(items);
  }

    @Test
    void testPlaceOrder() {
      // Place the order using controller
      Order savedOrder = orderController.placeOrder(testOrder).getBody();
        
    // Verify the order was saved
    assertNotNull(savedOrder);
    assertNotNull(savedOrder.getId());
    assertEquals("2024-02-14", savedOrder.getOrderDate());
    assertEquals(1, savedOrder.getItems().size());
    assertEquals(testMenuItem.getPrice() * 2, savedOrder.getTotalPrice());
  }
}