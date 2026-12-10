package com.example.approvalflow.dto;

import jakarta.validation.constraints.Size;

public record RequestActionDto(
        String actorUserId,
        @Size(max = 500, message = "Remarks must not exceed 500 characters")
        String remarks
) {
}
