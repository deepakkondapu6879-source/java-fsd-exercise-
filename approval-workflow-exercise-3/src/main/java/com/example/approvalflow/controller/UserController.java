package com.example.approvalflow.controller;

import com.example.approvalflow.common.ApiResponse;
import com.example.approvalflow.dto.CreateUserDto;
import com.example.approvalflow.dto.UserActiveUpdateDto;
import com.example.approvalflow.dto.UserResponseDto;
import com.example.approvalflow.enums.Role;
import com.example.approvalflow.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Manage workflow users (ADMIN, REVIEWER, USER)")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "List users with optional role and active filters")
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> getAllUsers(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(ApiResponse.success(
                "Users fetched successfully",
                userService.getAllUsers(role, active)
        ));
    }

    @Operation(summary = "Get a user by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDto>> getUserById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(
                "User fetched successfully",
                userService.getUserById(id)
        ));
    }

    @Operation(summary = "Create a new user")
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponseDto>> createUser(@Valid @RequestBody CreateUserDto dto) {
        UserResponseDto created = userService.createUser(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created successfully", created));
    }

    @Operation(summary = "Activate or deactivate a user")
    @PatchMapping("/{id}/active")
    public ResponseEntity<ApiResponse<UserResponseDto>> updateActive(
            @PathVariable String id,
            @Valid @RequestBody UserActiveUpdateDto dto) {
        return ResponseEntity.ok(ApiResponse.success(
                "User status updated",
                userService.setActive(id, dto.active())
        ));
    }
}
