package com.training.approvalworkflow.dto;

import com.training.approvalworkflow.enums.RequestCategory;
import com.training.approvalworkflow.enums.RequestPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateRequestDto(
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 2000) String description,
        @NotNull RequestCategory category,
        @NotNull RequestPriority priority) {
}
