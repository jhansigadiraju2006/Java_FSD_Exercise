package com.training.approvalworkflow.dto;

import java.time.Instant;

public record SlaResponseDto(
        Instant dueAt,
        Boolean breached,
        Instant breachedAt) {
}
