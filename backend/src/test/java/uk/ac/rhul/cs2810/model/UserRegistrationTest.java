package uk.ac.rhul.cs2810.model;

import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.model.UserRegistration.UserType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class UserRegistrationTest {

  /**
   * Tests the creation of a {@link UserRegistration} object using the constructor checking that the
   * username, password, and user type are set correctly.
   */
  @Test
  void testGetUserRegistration() {
    // Test 1
    UserRegistration user = new UserRegistration("Customer", "Customer", UserType.CUSTOMER);
    assertEquals("Customer", user.getUserName());
    assertEquals("Customer", user.getPassword());
    assertEquals(UserType.CUSTOMER, user.getUsertype());
  }

  /**
   * Tests the setter methods of the {@link UserRegistration} class and checks that the username,
   * password, and user type are updated correctly. Also checks that usernames and passwords are
   * stored in lowercase.
   */
  @Test
  void testUserRegistrationSetters() {
    // Test 2
    UserRegistration user = new UserRegistration("Waiter", "Waiter", UserType.WAITER);

    user.setUserName("KitchenStaff");
    user.setPassword("KitchenStaff");
    user.setUsertype(UserType.KITCHEN_STAFF);

    assertEquals("kitchenstaff", user.getUserName());
    assertEquals("kitchenstaff", user.getPassword());
    assertEquals(UserType.KITCHEN_STAFF, user.getUsertype());
  }

  /**
   * Tests the empty constructor of the {@link UserRegistration} class and checks
   * {@link UserRegistration} object is created.
   */
  @Test
  void testUserRegistrationEmptyConstructor() {
    // Test 3
    UserRegistration user = new UserRegistration();
    assertNotNull(user); // Check that an object is created
  }



}