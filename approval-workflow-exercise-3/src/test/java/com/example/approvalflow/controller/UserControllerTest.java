package com.example.approvalflow.controller;

import com.example.approvalflow.dto.UserResponseDto;
import com.example.approvalflow.enums.Role;
import com.example.approvalflow.exception.ResourceNotFoundException;
import com.example.approvalflow.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void getAllUsers_returnsApiResponseWithSafeDto() throws Exception {
        UserResponseDto asha = new UserResponseDto(
                "6744b0a1f1a2b3c4d5e6f004", "Asha Nair", "asha@approvalflow.test", Role.USER, true, 1);
        when(userService.getAllUsers(null, null)).thenReturn(List.of(asha));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].name").value("Asha Nair"))
                .andExpect(jsonPath("$.data[0].passwordHash").doesNotExist());
    }

    @Test
    void getUserById_notFound_returns404ErrorEnvelope() throws Exception {
        when(userService.getUserById("missing")).thenThrow(new ResourceNotFoundException("User not found: missing"));

        mockMvc.perform(get("/api/users/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/users/missing"));
    }

    @Test
    void createUser_invalidPayload_returns400WithFieldErrors() throws Exception {
        String badJson = """
                {
                  "name": "",
                  "email": "not-an-email",
                  "password": "short",
                  "role": "USER"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.name").exists());
    }

    @Test
    void updateActive_returns200() throws Exception {
        UserResponseDto updated = new UserResponseDto(
                "6744b0a1f1a2b3c4d5e6f004", "Asha Nair", "asha@approvalflow.test", Role.USER, false, 1);
        when(userService.setActive("6744b0a1f1a2b3c4d5e6f004", false)).thenReturn(updated);

        mockMvc.perform(patch("/api/users/6744b0a1f1a2b3c4d5e6f004/active")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.active").value(false));
    }

    @Test
    void createUser_validPayload_returns201() throws Exception {
        UserResponseDto created = new UserResponseDto(
                "new-id", "Kiran Rao", "kiran@approvalflow.test", Role.REVIEWER, true, 0);
        when(userService.createUser(any())).thenReturn(created);

        String json = """
                {
                  "name": "Kiran Rao",
                  "email": "kiran@approvalflow.test",
                  "password": "StrongPassword123",
                  "role": "REVIEWER"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.role").value("REVIEWER"));
    }
}
