package uk.ac.rhul.cs2810.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

/**
 * Test class for the ItemAvailabilityRequest DTO. Tests the constructors, getters, setters, and
 * JSON serialization/deserialization.
 * 
 * @author Restaurant Management System
 * @version 1.0
 */
@JsonTest
public class ItemAvailabilityRequestTest {

  /** Jackson JSON tester. */
  @Autowired
  private JacksonTester<ItemAvailabilityRequest> json;

  /**
   * Tests the default constructor. Verifies that a new instance can be created with the default
   * constructor.
   */
  @Test
  public void testDefaultConstructor() {
    ItemAvailabilityRequest request = new ItemAvailabilityRequest();

    assertNotNull(request, "ItemAvailabilityRequest instance should not be null");
    assertEquals(null, request.getOrderItemId(), "OrderItemId should be null by default");
    assertFalse(request.isAvailable(), "Available should be false by default");
  }

  /**
   * Tests the parameterized constructor. Verifies that a new instance can be created with the
   * parameterized constructor and that the fields are set correctly.
   */
  @Test
  public void testParameterizedConstructor() {
    Long testOrderItemId = 123L;
    boolean testAvailable = true;
    ItemAvailabilityRequest request = new ItemAvailabilityRequest(testOrderItemId, testAvailable);

    assertNotNull(request, "ItemAvailabilityRequest instance should not be null");
    assertEquals(testOrderItemId, request.getOrderItemId(),
        "OrderItemId should match the value passed to constructor");
    assertEquals(testAvailable, request.isAvailable(),
        "Available should match the value passed to constructor");
  }

  /**
   * Tests the getter and setter for orderItemId. Verifies that the getOrderItemId method returns
   * the correct value and that the setOrderItemId method correctly updates the field.
   */
  @Test
  public void testOrderItemIdGetterAndSetter() {
    ItemAvailabilityRequest request = new ItemAvailabilityRequest();

    Long testOrderItemId = 456L;
    request.setOrderItemId(testOrderItemId);

    assertEquals(testOrderItemId, request.getOrderItemId(),
        "getOrderItemId should return the value that was set");
  }

  /**
   * Tests the getter and setter for available. Verifies that the isAvailable method returns the
   * correct value and that the setAvailable method correctly updates the field.
   */
  @Test
  public void testAvailableGetterAndSetter() {
    ItemAvailabilityRequest request = new ItemAvailabilityRequest();

    request.setAvailable(true);
    assertTrue(request.isAvailable(), "isAvailable should return true after setting to true");

    request.setAvailable(false);
    assertFalse(request.isAvailable(), "isAvailable should return false after setting to false");
  }

  /**
   * Tests JSON serialization. Verifies that the ItemAvailabilityRequest object is correctly
   * serialized to JSON.
   */
  @Test
  public void testJsonSerialization() throws IOException {
    ItemAvailabilityRequest request = new ItemAvailabilityRequest(789L, true);

    JsonContent<ItemAvailabilityRequest> jsonContent = json.write(request);

    assertNotNull(jsonContent, "JSON content should not be null");
    jsonContent.assertThat().extractingJsonPathNumberValue("$.orderItemId").isEqualTo(789);
    jsonContent.assertThat().extractingJsonPathBooleanValue("$.available").isEqualTo(true);
  }

  /**
   * Tests JSON deserialization. Verifies that JSON can be correctly deserialized into an
   * ItemAvailabilityRequest object.
   */
  @Test
  public void testJsonDeserialization() throws IOException {
    String jsonContent = "{\"orderItemId\":789,\"available\":true}";

    ItemAvailabilityRequest request = json.parse(jsonContent).getObject();

    assertNotNull(request, "Deserialized object should not be null");
    assertEquals(789L, request.getOrderItemId(), "OrderItemId should match the value in JSON");
    assertEquals(true, request.isAvailable(), "Available should match the value in JSON");
  }

  /**
   * Tests JSON deserialization with missing fields. Verifies that JSON with missing fields can be
   * deserialized into an ItemAvailabilityRequest object with default values.
   */
  @Test
  public void testJsonDeserializationWithMissingFields() throws IOException {
    String jsonContent = "{}";

    ItemAvailabilityRequest request = json.parse(jsonContent).getObject();

    assertNotNull(request, "Deserialized object should not be null");
    assertEquals(null, request.getOrderItemId(),
        "OrderItemId should be null when not provided in JSON");
    assertFalse(request.isAvailable(), "Available should be false when not provided in JSON");
  }

  /**
   * Tests that multiple instances can have different values. Verifies that multiple instances of
   * ItemAvailabilityRequest can have different values for their fields.
   */
  @Test
  public void testMultipleInstances() {
    ItemAvailabilityRequest request1 = new ItemAvailabilityRequest(1L, true);
    ItemAvailabilityRequest request2 = new ItemAvailabilityRequest(2L, false);

    assertEquals(1L, request1.getOrderItemId(), "First instance should have orderItemId=1");
    assertTrue(request1.isAvailable(), "First instance should have available=true");

    assertEquals(2L, request2.getOrderItemId(), "Second instance should have orderItemId=2");
    assertFalse(request2.isAvailable(), "Second instance should have available=false");
  }
}


