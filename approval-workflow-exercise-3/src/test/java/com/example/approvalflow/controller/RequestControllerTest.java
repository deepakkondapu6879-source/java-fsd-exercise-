package com.example.approvalflow.controller;

import com.example.approvalflow.common.PagedResponse;
import com.example.approvalflow.dto.RequestResponseDto;
import com.example.approvalflow.enums.RequestCategory;
import com.example.approvalflow.enums.RequestPriority;
import com.example.approvalflow.enums.RequestStatus;
import com.example.approvalflow.exception.ConflictException;
import com.example.approvalflow.exception.ForbiddenException;
import com.example.approvalflow.exception.ResourceNotFoundException;
import com.example.approvalflow.model.ApprovalRequest.UserSnapshot;
import com.example.approvalflow.service.RequestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RequestController.class)
class RequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RequestService requestService;

    @Test
    void createRequest_validPayload_returns201() throws Exception {
        RequestResponseDto dto = sampleResponse("req-14", "REQ-2026-000014", RequestStatus.DRAFT);
        when(requestService.create(any())).thenReturn(dto);

        String json = """
                {
                  "title": "New monitor for design team",
                  "description": "A 27-inch monitor for the design workstation.",
                  "category": "IT",
                  "priority": "MEDIUM",
                  "createdByUserId": "6744b0a1f1a2b3c4d5e6f004"
                }
                """;

        mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.requestNo").value("REQ-2026-000014"))
                .andExpect(jsonPath("$.data.status").value("DRAFT"));
    }

    @Test
    void createRequest_invalidEnum_returns400() throws Exception {
        String json = """
                {
                  "title": "Monitor",
                  "description": "Details",
                  "category": "INVALID_CAT",
                  "priority": "MEDIUM",
                  "createdByUserId": "6744b0a1f1a2b3c4d5e6f004"
                }
                """;

        mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void listRequests_returnsPagedResponse() throws Exception {
        PagedResponse<RequestResponseDto> paged = new PagedResponse<>(
                List.of(sampleResponse("6744c0a1f1a2b3c4d5e6f703", "REQ-2026-000003", RequestStatus.PENDING)),
                0, 20, 1, 1, true
        );
        when(requestService.list(null, null, null, null, 0, 20, "createdAt", "desc")).thenReturn(paged);

        mockMvc.perform(get("/api/requests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].requestNo").value("REQ-2026-000003"));
    }

    @Test
    void getById_missingOrDeleted_returns404() throws Exception {
        when(requestService.getById("deleted-id")).thenThrow(new ResourceNotFoundException("Request not found: deleted-id"));

        mockMvc.perform(get("/api/requests/deleted-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void approve_forbiddenAndConflictCases_return403And409() throws Exception {
        when(requestService.approve(eq("req-3"), any()))
                .thenThrow(new ForbiddenException("Users with USER role cannot approve or reject requests"))
                .thenThrow(new ConflictException("Request cannot be decided from status: DRAFT"));

        String json = "{\"reviewerUserId\":\"6744b0a1f1a2b3c4d5e6f004\",\"reason\":\"ok\"}";

        mockMvc.perform(post("/api/requests/req-3/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(post("/api/requests/req-3/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    private RequestResponseDto sampleResponse(String id, String requestNo, RequestStatus status) {
        return new RequestResponseDto(
                id,
                requestNo,
                "New monitor for design team",
                "A 27-inch monitor for the design workstation.",
                RequestCategory.IT,
                RequestPriority.MEDIUM,
                status,
                new UserSnapshot("6744b0a1f1a2b3c4d5e6f004", "Asha Nair"),
                null,
                null,
                null,
                null,
                null,
                null,
                false,
                null,
                List.of(),
                Instant.now(),
                Instant.now(),
                0
        );
    }
}
