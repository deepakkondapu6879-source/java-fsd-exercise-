package com.example.usermanagement.service;

import com.example.usermanagement.dto.UserRequest;
import com.example.usermanagement.dto.UserResponse;
import com.example.usermanagement.exception.DuplicateEmailException;
import com.example.usermanagement.exception.ResourceNotFoundException;
import com.example.usermanagement.model.Status;
import com.example.usermanagement.model.User;
import com.example.usermanagement.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository; this.passwordEncoder = passwordEncoder;
    }
    public UserResponse createUser(UserRequest request) {
        if (request.getPassword() == null || request.getPassword().isBlank()) throw new IllegalArgumentException("Password is required when creating a user");
        String email = normalizeEmail(request.getEmail());
        if (userRepository.existsByEmailIgnoreCase(email)) throw new DuplicateEmailException("Email is already registered");
        User user = new User(); applyProfile(user, request); user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword())); user.setStatus(Status.ACTIVE);
        return toResponse(userRepository.save(user));
    }
    public List<UserResponse> getAllUsers() { return userRepository.findAll().stream().map(this::toResponse).toList(); }
    public UserResponse getUserById(String id) { return toResponse(findUser(id)); }
    public UserResponse updateUser(String id, UserRequest request) {
        User user = findUser(id); String email = normalizeEmail(request.getEmail());
        userRepository.findByEmailIgnoreCase(email).filter(existing -> !existing.getId().equals(id)).ifPresent(existing -> { throw new DuplicateEmailException("Email is already registered"); });
        applyProfile(user, request); user.setEmail(email);
        return toResponse(userRepository.save(user));
    }
    public void deleteUser(String id) { userRepository.delete(findUser(id)); }
    private User findUser(String id) { return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found: " + id)); }
    private void applyProfile(User user, UserRequest request) {
        user.setFirstName(request.getFirstName().trim()); user.setLastName(request.getLastName().trim());
        user.setMobileNumber(request.getMobileNumber());
    }
    private String normalizeEmail(String email) { return email.trim().toLowerCase(); }
    private UserResponse toResponse(User user) { return new UserResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getMobileNumber(), user.getStatus()); }
}
