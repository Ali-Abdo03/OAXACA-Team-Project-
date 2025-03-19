package uk.ac.rhul.cs2810.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

/**
 * Test class for the WaiterHelpRequest DTO. Tests the constructors, getters, and setters.
 * 
 * @author Restaurant Management System
 * @version 1.0
 */
public class WaiterHelpRequestTest {

  /**
   * Tests the default constructor. Verifies that a new instance can be created with the default
   * constructor and that the fields are initially null.
   */
  @Test
  public void testDefaultConstructor() {
    WaiterHelpRequest request = new WaiterHelpRequest();

    assertNull(request.getTableNumber(), "TableNumber should be null by default");
    assertNull(request.getMessage(), "Message should be null by default");
    assertNull(request.getOrderId(), "OrderId should be null by default");
    assertNull(request.getPriority(), "Priority should be null by default");
  }

  /**
   * Tests the parameterized constructor with table number and message. Verifies that a new instance
   * can be created with the parameterized constructor and that the fields are set correctly.
   */
  @Test
  public void testParameterizedConstructorWithTableAndMessage() {
    Integer testTableNumber = 5;
    String testMessage = "Need help with customer";

    WaiterHelpRequest request = new WaiterHelpRequest(testTableNumber, testMessage);

    assertEquals(testTableNumber, request.getTableNumber(),
        "TableNumber should match the value passed to constructor");
    assertEquals(testMessage, request.getMessage(),
        "Message should match the value passed to constructor");
    assertNull(request.getOrderId(), "OrderId should be null");
    assertNull(request.getPriority(), "Priority should be null");
  }

  /**
   * Tests the parameterized constructor with table number, message, and order ID. Verifies that a
   * new instance can be created with the parameterized constructor and that the fields are set
   * correctly.
   */
  @Test
  public void testParameterizedConstructorWithTableMessageAndOrder() {
    Integer testTableNumber = 5;
    String testMessage = "Need help with customer";
    Long testOrderId = 123L;

    WaiterHelpRequest request = new WaiterHelpRequest(testTableNumber, testMessage, testOrderId);

    assertEquals(testTableNumber, request.getTableNumber(),
        "TableNumber should match the value passed to constructor");
    assertEquals(testMessage, request.getMessage(),
        "Message should match the value passed to constructor");
    assertEquals(testOrderId, request.getOrderId(),
        "OrderId should match the value passed to constructor");
    assertNull(request.getPriority(), "Priority should be null");
  }

  /**
   * Tests the getters and setters. Verifies that the getters return the correct values and that the
   * setters correctly update the fields.
   */
  @Test
  public void testGettersAndSetters() {
    WaiterHelpRequest request = new WaiterHelpRequest();

    Integer testTableNumber = 7;
    request.setTableNumber(testTableNumber);

    String testMessage = "Updated message";
    request.setMessage(testMessage);

    Long testOrderId = 456L;
    request.setOrderId(testOrderId);

    Integer testPriority = 2;
    request.setPriority(testPriority);

    assertEquals(testTableNumber, request.getTableNumber(),
        "TableNumber should match the value that was set");
    assertEquals(testMessage, request.getMessage(), "Message should match the value that was set");
    assertEquals(testOrderId, request.getOrderId(), "OrderId should match the value that was set");
    assertEquals(testPriority, request.getPriority(),
        "Priority should match the value that was set");
  }
}