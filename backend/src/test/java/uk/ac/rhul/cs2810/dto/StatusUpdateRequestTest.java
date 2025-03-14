package uk.ac.rhul.cs2810.dto;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

/**
 * Test class for the StatusUpdateRequest DTO. Tests the constructors, getters, setters, and JSON
 * serialization/deserialization.
 * 
 * @author Restaurant Management System
 * @version 1.0
 */
@JsonTest
public class StatusUpdateRequestTest {

  @Autowired
  private JacksonTester<StatusUpdateRequest> json;

  /**
   * Tests the default constructor. Verifies that a new instance can be created with the default
   * constructor and that the status field is initially null.
   */
  @Test
  public void testDefaultConstructor() {
    StatusUpdateRequest request = new StatusUpdateRequest();

    assertNotNull(request, "StatusUpdateRequest instance should not be null");
    assertNull(request.getStatus(), "Status should be null when using default constructor");
  }

  /**
   * Tests the parameterized constructor. Verifies that a new instance can be created with the
   * parameterized constructor and that the status field is set correctly.
   */
  @Test
  public void testParameterizedConstructor() {
    String testStatus = "PREPARING";
    StatusUpdateRequest request = new StatusUpdateRequest(testStatus);

    assertNotNull(request, "StatusUpdateRequest instance should not be null");
    assertEquals(testStatus, request.getStatus(),
        "Status should match the value passed to constructor");
  }

  /**
   * Tests the getter method. Verifies that the getStatus method returns the correct value.
   */
  @Test
  public void testGetStatus() {
    String testStatus = "COMPLETED";
    StatusUpdateRequest request = new StatusUpdateRequest();
    request.setStatus(testStatus);

    assertEquals(testStatus, request.getStatus(), "getStatus should return the value that was set");
  }

  /**
   * Tests the setter method. Verifies that the setStatus method correctly updates the status field.
   */
  @Test
  public void testSetStatus() {
    StatusUpdateRequest request = new StatusUpdateRequest("PENDING");

    String newStatus = "READY";
    request.setStatus(newStatus);

    assertEquals(newStatus, request.getStatus(),
        "Status should be updated after calling setStatus");
  }

  /**
   * Tests JSON serialization. Verifies that the StatusUpdateRequest object is correctly serialized
   * to JSON.
   */
  @Test
  public void testJsonSerialization() throws IOException {
    StatusUpdateRequest request = new StatusUpdateRequest("CANCELLED");

    JsonContent<StatusUpdateRequest> jsonContent = json.write(request);

    assertNotNull(jsonContent, "JSON content should not be null");
    jsonContent.assertThat().extractingJsonPathStringValue("$.status").isEqualTo("CANCELLED");
  }

  /**
   * Tests JSON deserialization. Verifies that JSON can be correctly deserialized into a
   * StatusUpdateRequest object.
   */
  @Test
  public void testJsonDeserialization() throws IOException {
    String jsonContent = "{\"status\":\"PREPARING\"}";

    StatusUpdateRequest request = json.parse(jsonContent).getObject();

    assertNotNull(request, "Deserialized object should not be null");
    assertEquals("PREPARING", request.getStatus(), "Status should match the value in JSON");
  }

  /**
   * Tests JSON deserialization with missing status field. Verifies that JSON without a status field
   * can be deserialized into a StatusUpdateRequest object with a null status.
   */
  @Test
  public void testJsonDeserializationWithMissingStatus() throws IOException {
    String jsonContent = "{}";

    StatusUpdateRequest request = json.parse(jsonContent).getObject();

    assertNotNull(request, "Deserialized object should not be null");
    assertNull(request.getStatus(), "Status should be null when not provided in JSON");
  }

  /**
   * Tests JSON deserialization with null status value. Verifies that JSON with a null status value
   * can be deserialized into a StatusUpdateRequest object with a null status.
   */
  @Test
  public void testJsonDeserializationWithNullStatus() throws IOException {
    String jsonContent = "{\"status\":null}";

    StatusUpdateRequest request = json.parse(jsonContent).getObject();

    assertNotNull(request, "Deserialized object should not be null");
    assertNull(request.getStatus(), "Status should be null when provided as null in JSON");
  }

  /**
   * Tests that the status field can be updated multiple times. Verifies that the status field can
   * be updated multiple times and always reflects the most recent value.
   */
  @Test
  public void testMultipleStatusUpdates() {
    StatusUpdateRequest request = new StatusUpdateRequest("PENDING");

    assertEquals("PENDING", request.getStatus(), "Initial status should be PENDING");

    request.setStatus("PREPARING");
    assertEquals("PREPARING", request.getStatus(), "Status should be updated to PREPARING");

    request.setStatus("READY");
    assertEquals("READY", request.getStatus(), "Status should be updated to READY");

    request.setStatus("COMPLETED");
    assertEquals("COMPLETED", request.getStatus(), "Status should be updated to COMPLETED");
  }

  /**
   * Tests that the status field can be set to null. Verifies that the status field can be
   * explicitly set to null.
   */
  @Test
  public void testSetNullStatus() {
    StatusUpdateRequest request = new StatusUpdateRequest("PENDING");

    assertEquals("PENDING", request.getStatus(), "Initial status should be PENDING");

    request.setStatus(null);
    assertNull(request.getStatus(), "Status should be null after setting to null");
  }
}


