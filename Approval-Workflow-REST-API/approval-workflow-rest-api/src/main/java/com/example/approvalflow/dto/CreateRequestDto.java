package com.example.approvalflow.dto;
import com.example.approvalflow.enums.*;
import jakarta.validation.constraints.*;
public record CreateRequestDto(@NotBlank @Size(max=120) String title, @NotBlank @Size(max=2000) String description,
 @NotNull RequestCategory category, @NotNull RequestPriority priority, @NotBlank String createdByUserId) {}
