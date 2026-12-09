package com.example.usermanagement.controller;

import com.example.usermanagement.dto.UserRequest;
import com.example.usermanagement.dto.UserResponse;
import com.example.usermanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) { this.userService = userService; }
    @PostMapping public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(request));
    }
    @GetMapping public List<UserResponse> getAllUsers() { return userService.getAllUsers(); }
    @GetMapping("/{id}") public UserResponse getUserById(@PathVariable String id) { return userService.getUserById(id); }
    @PutMapping("/{id}") public UserResponse updateUser(@PathVariable String id, @Valid @RequestBody UserRequest request) {
        return userService.updateUser(id, request);
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        userService.deleteUser(id); return ResponseEntity.noContent().build();
    }
}
