package uk.ac.rhul.cs2810.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

/**
 * Test class for the OrderConfirmationRequest DTO. Tests the constructors, getters, setters, and
 * JSON serialization/deserialization.
 * 
 * @author Restaurant Management System
 * @version 1.0
 */
@JsonTest
public class OrderConfirmationRequestTest {

  /** Jackson JSON tester. */
  @Autowired
  private JacksonTester<OrderConfirmationRequest> json;

  /**
   * Tests the default constructor. Verifies that a new instance can be created with the default
   * constructor and that the fields are initially null.
   */
  @Test
  public void testDefaultConstructor() {
    OrderConfirmationRequest request = new OrderConfirmationRequest();

    assertNotNull(request, "OrderConfirmationRequest instance should not be null");
    assertNull(request.getOrderId(), "OrderId should be null by default");
    assertNull(request.getItemAvailabilities(), "ItemAvailabilities should be null by default");
  }

  /**
   * Tests the parameterized constructor. Verifies that a new instance can be created with the
   * parameterized constructor and that the fields are set correctly.
   */
  @Test
  public void testParameterizedConstructor() {
    Long testOrderId = 123L;
    List<ItemAvailabilityRequest> testItemAvailabilities = new ArrayList<>();
    testItemAvailabilities.add(new ItemAvailabilityRequest(456L, true));

    OrderConfirmationRequest request =
        new OrderConfirmationRequest(testOrderId, testItemAvailabilities);

    assertNotNull(request, "OrderConfirmationRequest instance should not be null");
    assertEquals(testOrderId, request.getOrderId(),
        "OrderId should match the value passed to constructor");
    assertEquals(testItemAvailabilities, request.getItemAvailabilities(),
        "ItemAvailabilities should match the value passed to constructor");
  }

  /**
   * Tests the getter and setter for orderId. Verifies that the getOrderId method returns the
   * correct value and that the setOrderId method correctly updates the field.
   */
  @Test
  public void testOrderIdGetterAndSetter() {
    OrderConfirmationRequest request = new OrderConfirmationRequest();

    Long testOrderId = 789L;
    request.setOrderId(testOrderId);

    assertEquals(testOrderId, request.getOrderId(),
        "getOrderId should return the value that was set");
  }

  /**
   * Tests the getter and setter for itemAvailabilities. Verifies that the getItemAvailabilities
   * method returns the correct value and that the setItemAvailabilities method correctly updates
   * the field.
   */
  @Test
  public void testItemAvailabilitiesGetterAndSetter() {
    OrderConfirmationRequest request = new OrderConfirmationRequest();

    List<ItemAvailabilityRequest> testItemAvailabilities = new ArrayList<>();
    testItemAvailabilities.add(new ItemAvailabilityRequest(456L, true));
    testItemAvailabilities.add(new ItemAvailabilityRequest(789L, false));

    request.setItemAvailabilities(testItemAvailabilities);

    assertEquals(testItemAvailabilities, request.getItemAvailabilities(),
        "getItemAvailabilities should return the value that was set");
    assertEquals(2, request.getItemAvailabilities().size(),
        "ItemAvailabilities should contain 2 items");
  }

  /**
   * Tests JSON serialization. Verifies that the OrderConfirmationRequest object is correctly
   * serialized to JSON.
   */
  @Test
  public void testJsonSerialization() throws IOException {
    List<ItemAvailabilityRequest> testItemAvailabilities = new ArrayList<>();
    testItemAvailabilities.add(new ItemAvailabilityRequest(456L, true));
    testItemAvailabilities.add(new ItemAvailabilityRequest(789L, false));

    OrderConfirmationRequest request = new OrderConfirmationRequest(123L, testItemAvailabilities);

    JsonContent<OrderConfirmationRequest> jsonContent = json.write(request);

    assertNotNull(jsonContent, "JSON content should not be null");
    jsonContent.assertThat().extractingJsonPathNumberValue("$.orderId").isEqualTo(123);
    jsonContent.assertThat().extractingJsonPathArrayValue("$.itemAvailabilities").hasSize(2);
    jsonContent.assertThat().extractingJsonPathNumberValue("$.itemAvailabilities[0].orderItemId")
        .isEqualTo(456);
    jsonContent.assertThat().extractingJsonPathBooleanValue("$.itemAvailabilities[0].available")
        .isEqualTo(true);
    jsonContent.assertThat().extractingJsonPathNumberValue("$.itemAvailabilities[1].orderItemId")
        .isEqualTo(789);
    jsonContent.assertThat().extractingJsonPathBooleanValue("$.itemAvailabilities[1].available")
        .isEqualTo(false);
  }

  /**
   * Tests JSON deserialization. Verifies that JSON can be correctly deserialized into an
   * OrderConfirmationRequest object.
   */
  @Test
  public void testJsonDeserialization() throws IOException {
    String jsonContent =
        "{\"orderId\":123,\"itemAvailabilities\":[" + "{\"orderItemId\":456,\"available\":true},"
            + "{\"orderItemId\":789,\"available\":false}]}";

    OrderConfirmationRequest request = json.parse(jsonContent).getObject();

    assertNotNull(request, "Deserialized object should not be null");
    assertEquals(123L, request.getOrderId(), "OrderId should match the value in JSON");
    assertNotNull(request.getItemAvailabilities(), "ItemAvailabilities should not be null");
    assertEquals(2, request.getItemAvailabilities().size(),
        "ItemAvailabilities should contain 2 items");
    assertEquals(456L, request.getItemAvailabilities().get(0).getOrderItemId(),
        "First item's orderItemId should match the value in JSON");
    assertTrue(request.getItemAvailabilities().get(0).isAvailable(),
        "First item's available should match the value in JSON");
    assertEquals(789L, request.getItemAvailabilities().get(1).getOrderItemId(),
        "Second item's orderItemId should match the value in JSON");
    assertEquals(false, request.getItemAvailabilities().get(1).isAvailable(),
        "Second item's available should match the value in JSON");
  }

  /**
   * Tests JSON deserialization with missing fields. Verifies that JSON with missing fields can be
   * deserialized into an OrderConfirmationRequest object with default values.
   */
  @Test
  public void testJsonDeserializationWithMissingFields() throws IOException {
    String jsonContent = "{}";

    OrderConfirmationRequest request = json.parse(jsonContent).getObject();

    assertNotNull(request, "Deserialized object should not be null");
    assertNull(request.getOrderId(), "OrderId should be null when not provided in JSON");
    assertNull(request.getItemAvailabilities(),
        "ItemAvailabilities should be null when not provided in JSON");
  }

  /**
   * Tests that the itemAvailabilities list can be modified. Verifies that items can be added to and
   * removed from the itemAvailabilities list.
   */
  @Test
  public void testModifyItemAvailabilities() {
    OrderConfirmationRequest request = new OrderConfirmationRequest();

    List<ItemAvailabilityRequest> itemAvailabilities = new ArrayList<>();
    request.setItemAvailabilities(itemAvailabilities);

    assertEquals(0, request.getItemAvailabilities().size(),
        "ItemAvailabilities should be empty initially");

    // Add an item
    itemAvailabilities.add(new ItemAvailabilityRequest(123L, true));
    assertEquals(1, request.getItemAvailabilities().size(),
        "ItemAvailabilities should have 1 item after adding");

    // Add another item
    itemAvailabilities.add(new ItemAvailabilityRequest(456L, false));
    assertEquals(2, request.getItemAvailabilities().size(),
        "ItemAvailabilities should have 2 items after adding another");

    // Remove an item
    itemAvailabilities.remove(0);
    assertEquals(1, request.getItemAvailabilities().size(),
        "ItemAvailabilities should have 1 item after removing one");
    assertEquals(456L, request.getItemAvailabilities().get(0).getOrderItemId(),
        "Remaining item should have orderItemId=456");
  }
}

