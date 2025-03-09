package uk.ac.rhul.cs2810.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import uk.ac.rhul.cs2810.model.LoginRequest;
import uk.ac.rhul.cs2810.model.UserRegistration;
import uk.ac.rhul.cs2810.repository.UserRegistrationRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Controller for handling user authentication operations.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {
    
    @Autowired
    private UserRegistrationRepository userRepository;
    
    /**
     * Endpoint to authenticate users (login).
     * 
     * @param loginRequest containing username and password
     * @return ResponseEntity with authentication result
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        String userName = loginRequest.getUserName().toLowerCase();
        String password = loginRequest.getPassword().toLowerCase();
        
        Optional<UserRegistration> userOpt = userRepository.findByUserName(userName);
        
        if (userOpt.isPresent()) {
            UserRegistration user = userOpt.get();
            
            if (user.getPassword().equals(password)) {
                // Check if user is a waiter if that's the specific role being checked
                if (user.getUsertype() == UserRegistration.UserType.WAITER) {
                    // Create success response with user details (excluding password)
                    Map<String, Object> response = new HashMap<>();
                    response.put("id", user.getId());
                    response.put("userName", user.getUserName());
                    response.put("userType", user.getUsertype());
                    response.put("message", "Login successful");
                    
                    return ResponseEntity.ok(response);
                } else {
                    // User exists but is not a waiter
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Access denied: User is not authorized as a waiter");
                }
            }
        }
        
        // Invalid credentials
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body("Invalid username or password");
    }
    
    /**
     * Endpoint to verify if a user exists and has waiter privileges.
     * Can be used for preliminary checks before redirecting to login.
     * 
     * @param userName the username to check
     * @return ResponseEntity with verification result
     */
    @GetMapping("/verify-waiter/{userName}")
    public ResponseEntity<?> verifyWaiterExists(@PathVariable String userName) {
        Optional<UserRegistration> userOpt = userRepository.findByUserName(userName.toLowerCase());
        
        if (userOpt.isPresent() && 
            userOpt.get().getUsertype() == UserRegistration.UserType.WAITER) {
            return ResponseEntity.ok(true);
        }
        
        return ResponseEntity.ok(false);
    }
}