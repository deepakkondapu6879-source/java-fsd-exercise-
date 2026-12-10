package com.example.approvalflow.dto;

import com.example.approvalflow.enums.RequestCategory;
import com.example.approvalflow.enums.RequestPriority;
import com.example.approvalflow.enums.RequestStatus;
import com.example.approvalflow.model.ApprovalRequest;

import java.time.Instant;
import java.util.List;

public record RequestResponseDto(
        String id,
        String requestNo,
        String title,
        String description,
        RequestCategory category,
        RequestPriority priority,
        RequestStatus status,
        ApprovalRequest.UserSnapshot createdBy,
        ApprovalRequest.UserSnapshot assignedReviewer,
        Instant submittedAt,
        ApprovalRequest.SlaInfo sla,
        Instant escalatedAt,
        ApprovalRequest.Decision decision,
        Instant closedAt,
        boolean archived,
        Instant archivedAt,
        List<ApprovalRequest.HistoryEntry> history,
        Instant createdAt,
        Instant updatedAt,
        int version
) {
    public static RequestResponseDto from(ApprovalRequest request) {
        return new RequestResponseDto(
                request.getId(),
                request.getRequestNo(),
                request.getTitle(),
                request.getDescription(),
                request.getCategory(),
                request.getPriority(),
                request.getStatus(),
                request.getCreatedBy(),
                request.getAssignedReviewer(),
                request.getSubmittedAt(),
                request.getSla(),
                request.getEscalatedAt(),
                request.getDecision(),
                request.getClosedAt(),
                request.isArchived(),
                request.getArchivedAt(),
                request.getHistory(),
                request.getCreatedAt(),
                request.getUpdatedAt(),
                request.getVersion()
        );
    }
}
