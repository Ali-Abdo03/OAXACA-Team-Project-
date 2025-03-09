package uk.ac.rhul.cs2810.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.EntityManager;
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
    private LoginRequest validWaiterLogin;
    private LoginRequest invalidLogin;

    @BeforeEach
    public void setup() {
        userRepository.deleteAll();
        entityManager.flush();

        waiterUser = new UserRegistration("testwaiter", "password123", UserType.WAITER);
        customerUser = new UserRegistration("testcustomer", "password123", UserType.CUSTOMER);
        
        userRepository.save(waiterUser);
        userRepository.save(customerUser);

        validWaiterLogin = new LoginRequest("testwaiter", "password123");
        invalidLogin = new LoginRequest("wronguser", "wrongpassword");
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
    public void testNonWaiterLogin() throws Exception {
        LoginRequest customerLogin = new LoginRequest("testcustomer", "password123");
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(customerLogin)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied: User is not authorized as a waiter"));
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
}