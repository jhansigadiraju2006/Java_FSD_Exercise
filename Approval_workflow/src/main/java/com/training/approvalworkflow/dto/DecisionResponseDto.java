package com.training.approvalworkflow.dto;

import java.time.Instant;

public record DecisionResponseDto(
        String outcome,
        RequestActorDto by,
        String reason,
        Instant at) {
}
