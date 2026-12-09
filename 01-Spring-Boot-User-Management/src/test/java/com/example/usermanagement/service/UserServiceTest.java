package com.example.usermanagement.service;

import com.example.usermanagement.dto.UserRequest;
import com.example.usermanagement.dto.UserResponse;
import com.example.usermanagement.exception.DuplicateEmailException;
import com.example.usermanagement.model.Status;
import com.example.usermanagement.model.User;
import com.example.usermanagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock UserRepository repository;
    UserService service;
    @BeforeEach void setUp() { service = new UserService(repository, new BCryptPasswordEncoder()); }
    @Test void createUserHashesPasswordAndOmitsItFromResponse() {
        UserRequest request = request();
        when(repository.existsByEmailIgnoreCase("arun@example.com")).thenReturn(false);
        when(repository.save(any(User.class))).thenAnswer(inv -> { User u=inv.getArgument(0); u.setId("abc123"); return u; });
        UserResponse response = service.createUser(request);
        assertEquals("abc123", response.id()); assertEquals(Status.ACTIVE, response.status());
        verify(repository).save(argThat(u -> !"StrongPass123".equals(u.getPasswordHash()) && new BCryptPasswordEncoder().matches("StrongPass123", u.getPasswordHash())));
    }
    @Test void createUserRejectsDuplicateEmail() {
        when(repository.existsByEmailIgnoreCase("arun@example.com")).thenReturn(true);
        assertThrows(DuplicateEmailException.class, () -> service.createUser(request()));
        verify(repository, never()).save(any());
    }
    @Test void getMissingUserThrowsNotFound() {
        when(repository.findById("missing")).thenReturn(Optional.empty());
        assertThrows(com.example.usermanagement.exception.ResourceNotFoundException.class, () -> service.getUserById("missing"));
    }
    private UserRequest request() {
        UserRequest r=new UserRequest(); r.setFirstName("Arun"); r.setLastName("Kumar"); r.setEmail("Arun@Example.com");
        r.setPassword("StrongPass123"); r.setMobileNumber("9876543210"); return r;
    }
}
