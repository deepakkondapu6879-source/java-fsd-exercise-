
package com.example.approvalflow.controller;

import com.example.approvalflow.common.ApiResponse;
import com.example.approvalflow.dto.UserResponseDto;
import com.example.approvalflow.model.User;
import com.example.approvalflow.service.UserService;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<List<UserResponseDto>> list() {
        return ApiResponse.success(
                "Users retrieved",
                service.list()
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<UserResponseDto> get(@PathVariable String id) {
        return ApiResponse.success(
                "User retrieved",
                service.get(id)
        );
    }

    @PostMapping
    public ApiResponse<UserResponseDto> create(@RequestBody User user) {
        return ApiResponse.success(
                "User created",
                service.create(user)
        );
    }

    @PatchMapping("/{id}/active")
    public ApiResponse<UserResponseDto> active(
            @PathVariable String id,
            @RequestParam boolean value) {
        return ApiResponse.success(
                "User active status updated",
                service.setActive(id, value)
        );
    }
}

