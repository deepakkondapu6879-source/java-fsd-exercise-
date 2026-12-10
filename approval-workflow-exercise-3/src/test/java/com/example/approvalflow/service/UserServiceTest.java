package com.example.approvalflow.service;

import com.example.approvalflow.dto.CreateUserDto;
import com.example.approvalflow.dto.UserResponseDto;
import com.example.approvalflow.enums.Role;
import com.example.approvalflow.exception.BadRequestException;
import com.example.approvalflow.exception.DuplicateEmailException;
import com.example.approvalflow.exception.ResourceNotFoundException;
import com.example.approvalflow.model.User;
import com.example.approvalflow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, passwordEncoder);
    }

    @Test
    void createUser_normalizesEmailHashesPasswordAndReturnsSafeDto() {
        CreateUserDto dto = new CreateUserDto("  Asha Nair ", " ASHA@ApprovalFlow.TEST ", "StrongPass123", Role.USER);
        when(userRepository.existsByEmailIgnoreCase("asha@approvalflow.test")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass123")).thenReturn("$2a$10$encodedHash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId("6744b0a1f1a2b3c4d5e6f004");
            return u;
        });

        UserResponseDto result = userService.createUser(dto);

        assertEquals("6744b0a1f1a2b3c4d5e6f004", result.id());
        assertEquals("Asha Nair", result.name());
        assertEquals("asha@approvalflow.test", result.email());
        assertEquals(Role.USER, result.role());
        assertTrue(result.active());
        verify(passwordEncoder).encode("StrongPass123");
    }

    @Test
    void createUser_duplicateEmail_throwsConflict() {
        CreateUserDto dto = new CreateUserDto("Asha", "asha@approvalflow.test", "StrongPass123", Role.USER);
        when(userRepository.existsByEmailIgnoreCase("asha@approvalflow.test")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> userService.createUser(dto));
        verify(userRepository, never()).save(any());
    }

    @Test
    void setActive_updatesActiveFlagAndVersion() {
        User user = user("6744b0a1f1a2b3c4d5e6f004", "Asha Nair", Role.USER, true);
        when(userRepository.findById("6744b0a1f1a2b3c4d5e6f004")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponseDto updated = userService.setActive("6744b0a1f1a2b3c4d5e6f004", false);

        assertFalse(updated.active());
        assertEquals(1, user.getVersion());
    }

    @Test
    void findActiveUserOrThrow_inactiveUser_throwsBadRequest() {
        User inactive = user("6744b0a1f1a2b3c4d5e6f007", "Suresh Babu", Role.USER, false);
        when(userRepository.findById("6744b0a1f1a2b3c4d5e6f007")).thenReturn(Optional.of(inactive));

        assertThrows(BadRequestException.class,
                () -> userService.findActiveUserOrThrow("6744b0a1f1a2b3c4d5e6f007", "Creator"));
    }

    @Test
    void getUserById_missing_throwsNotFound() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById("missing"));
    }

    @Test
    void getAllUsers_filtersByRoleAndActive() {
        User reviewer = user("u2", "Ravi Kumar", Role.REVIEWER, true);
        when(userRepository.findByRoleAndActiveTrue(Role.REVIEWER)).thenReturn(List.of(reviewer));

        List<UserResponseDto> result = userService.getAllUsers(Role.REVIEWER, true);

        assertEquals(1, result.size());
        assertEquals("Ravi Kumar", result.get(0).name());
    }

    private User user(String id, String name, Role role, boolean active) {
        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setEmail(name.toLowerCase().replace(" ", "") + "@approvalflow.test");
        user.setPasswordHash("$2a$10$secret");
        user.setRole(role);
        user.setActive(active);
        user.setVersion(0);
        return user;
    }
}
