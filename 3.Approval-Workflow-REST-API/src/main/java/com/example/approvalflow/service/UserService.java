package com.example.approvalflow.service;

import com.example.approvalflow.dto.UserResponseDto;
import com.example.approvalflow.exception.*;
import com.example.approvalflow.model.User;
import com.example.approvalflow.repository.UserRepository;

import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;

@Service
public class UserService {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    public List<UserResponseDto> list() {
        return users.findAll().stream()
                .map(this::dto)
                .toList();
    }

    public UserResponseDto get(String id) {
        return dto(users.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")));
    }

    public UserResponseDto create(User user) {

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new BadRequestException("Email is required");
        }

        if (users.existsByEmailIgnoreCase(user.getEmail().trim())) {
            throw new BadRequestException("Email already exists");
        }

        user.setId(null);
        user.setEmail(user.getEmail().trim());
        user.setActive(true);
        user.setActiveRequestCount(0);
        user.setVersion(0);

        Instant now = Instant.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        return dto(users.save(user));
    }

    public User getActiveUser(String id) {
        User user = users.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found: " + id));

        if (!user.isActive()) {
            throw new BadRequestException("User is inactive");
        }

        return user;
    }

    public UserResponseDto setActive(String id, boolean active) {
        User user = users.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        user.setActive(active);
        user.setUpdatedAt(Instant.now());
        user.setVersion(user.getVersion() + 1);

        return dto(users.save(user));
    }

    private UserResponseDto dto(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                user.getActiveRequestCount()
        );
    }
}

