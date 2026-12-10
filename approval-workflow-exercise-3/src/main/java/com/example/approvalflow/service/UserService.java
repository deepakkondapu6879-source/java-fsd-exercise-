package com.example.approvalflow.service;

import com.example.approvalflow.dto.CreateUserDto;
import com.example.approvalflow.dto.UserResponseDto;
import com.example.approvalflow.enums.Role;
import com.example.approvalflow.exception.BadRequestException;
import com.example.approvalflow.exception.DuplicateEmailException;
import com.example.approvalflow.exception.ResourceNotFoundException;
import com.example.approvalflow.model.User;
import com.example.approvalflow.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserResponseDto> getAllUsers(Role role, Boolean active) {
        List<User> users;
        if (role != null && Boolean.TRUE.equals(active)) {
            users = userRepository.findByRoleAndActiveTrue(role);
        } else if (role != null) {
            users = userRepository.findByRole(role);
        } else if (Boolean.TRUE.equals(active)) {
            users = userRepository.findByActiveTrue();
        } else {
            users = userRepository.findAll();
        }
        return users.stream()
                .filter(user -> active == null || user.isActive() == active)
                .map(this::toDto)
                .toList();
    }

    public UserResponseDto getUserById(String id) {
        return toDto(findUserOrThrow(id, "User"));
    }

    public UserResponseDto createUser(CreateUserDto dto) {
        String normalizedEmail = dto.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException("Email already registered: " + normalizedEmail);
        }

        Instant now = Instant.now();
        User user = new User();
        user.setName(dto.name().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(dto.password()));
        user.setRole(dto.role());
        user.setActive(true);
        user.setActiveRequestCount(0);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        user.setVersion(0);

        return toDto(userRepository.save(user));
    }

    public UserResponseDto setActive(String id, boolean active) {
        User user = findUserOrThrow(id, "User");
        user.setActive(active);
        user.setUpdatedAt(Instant.now());
        user.setVersion(user.getVersion() + 1);
        return toDto(userRepository.save(user));
    }

    public User findUserOrThrow(String id, String label) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(label + " not found: " + id));
    }

    public User findActiveUserOrThrow(String id, String label) {
        User user = findUserOrThrow(id, label);
        if (!user.isActive()) {
            throw new BadRequestException(label + " is inactive: " + user.getName());
        }
        return user;
    }

    public UserResponseDto toDto(User user) {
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
