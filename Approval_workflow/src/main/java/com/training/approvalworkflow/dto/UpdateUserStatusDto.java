package com.training.approvalworkflow.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusDto(@NotNull Boolean active) {
}
