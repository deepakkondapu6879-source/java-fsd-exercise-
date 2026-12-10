package com.example.approvalflow.dto;

import jakarta.validation.constraints.NotBlank;

public record ReassignReviewerDto(
        @NotBlank(message = "Admin user ID is required")
        String adminUserId,

        @NotBlank(message = "New reviewer user ID is required")
        String reviewerUserId
) {
}
