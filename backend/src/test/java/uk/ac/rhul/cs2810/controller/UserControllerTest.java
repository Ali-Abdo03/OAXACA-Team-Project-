package uk.ac.rhul.cs2810.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.rhul.cs2810.model.LoginRequest;
import uk.ac.rhul.cs2810.model.UserRegistration;
import uk.ac.rhul.cs2810.model.UserRegistration.UserType;
import uk.ac.rhul.cs2810.repository.UserRegistrationRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRegistrationRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EntityManager entityManager;

    private UserRegistration waiterUser;
    private UserRegistration customerUser;
    private UserRegistration kitchenUser;
    private LoginRequest validWaiterLogin;
    private LoginRequest validKitchenLogin;
    private LoginRequest invalidLogin;

    @BeforeEach
    public void setup() {
        userRepository.deleteAll();
        entityManager.flush();

        waiterUser = new UserRegistration("testwaiter", "password123", UserType.WAITER);
        customerUser = new UserRegistration("testcustomer", "password123", UserType.CUSTOMER);
        kitchenUser = new UserRegistration("testkitchen", "password123", UserType.KITCHEN_STAFF);
        
        userRepository.save(waiterUser);
        userRepository.save(customerUser);
        userRepository.save(kitchenUser);

        validWaiterLogin = new LoginRequest("testwaiter", "password123", "waiter");
        validKitchenLogin = new LoginRequest("testkitchen", "password123", "kitchen");
        invalidLogin = new LoginRequest("wronguser", "wrongpassword", "waiter");
    }

    @Test
    public void testSuccessfulWaiterLogin() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validWaiterLogin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userName").value("testwaiter"))
                .andExpect(jsonPath("$.userType").value("WAITER"))
                .andExpect(jsonPath("$.message").value("Login successful"));
    }

    @Test
    public void testSuccessfulKitchenLogin() throws Exception {
      mockMvc
          .perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(validKitchenLogin)))
          .andExpect(status().isOk()).andExpect(jsonPath("$.userName").value("testkitchen"))
          .andExpect(jsonPath("$.userType").value("KITCHEN_STAFF"))
          .andExpect(jsonPath("$.message").value("Login successful"));
    }

    @Test
    public void testNonWaiterLogin() throws Exception {
      LoginRequest customerLogin = new LoginRequest("testcustomer", "password123", "waiter");
      mockMvc
          .perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(customerLogin)))
          .andExpect(status().isForbidden())
          .andExpect(content().string("Access denied: User is not authorized as waiter"));
    }

    @Test
    public void testNonKitchenLogin() throws Exception {
      LoginRequest customerLogin = new LoginRequest("testcustomer", "password123", "kitchen");
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(customerLogin)))
                .andExpect(status().isForbidden())
          .andExpect(content().string("Access denied: User is not authorized as kitchen"));
    }

    @Test
    public void testInvalidCredentialsLogin() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidLogin)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Invalid username or password"));
    }

    @Test
    public void testVerifyWaiterAccessSuccess() throws Exception {
        mockMvc.perform(get("/api/auth/verify-waiter/testwaiter"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    public void testVerifyWaiterAccessNonWaiter() throws Exception {
        mockMvc.perform(get("/api/auth/verify-waiter/testcustomer"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    public void testVerifyKitchenAccessSuccess() throws Exception {
      mockMvc.perform(get("/api/auth/verify-kitchen/testkitchen")).andExpect(status().isOk())
          .andExpect(content().string("true"));
    }

    @Test
    public void testVerifyKitchenAccessNonKitchen() throws Exception {
      mockMvc.perform(get("/api/auth/verify-kitchen/testcustomer")).andExpect(status().isOk())
          .andExpect(content().string("false"));
    }
}