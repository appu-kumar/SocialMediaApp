package org.appulearning.socialmediaapp.controller;

import lombok.RequiredArgsConstructor;

import org.appulearning.socialmediaapp.entity.User;
import org.appulearning.socialmediaapp.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    // Create User
    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody Map<String, Object> body) {
        String username = body.get("username").toString();
        boolean isPremium = Boolean.parseBoolean(body.get("isPremium").toString());

        User user = new User();
        user.setUsername(username);
        user.setPremium(isPremium);

        userRepository.save(user);
        return ResponseEntity.ok(user);
    }

    // Get All Users
    @GetMapping
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    // Get User by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(
                userRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("User not found"))
        );
    }
}
