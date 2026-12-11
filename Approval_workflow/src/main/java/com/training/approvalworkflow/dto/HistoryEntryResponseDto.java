package com.training.approvalworkflow.dto;

import com.training.approvalworkflow.enums.RequestStatus;
import java.time.Instant;

public record HistoryEntryResponseDto(
        String action,
        RequestStatus fromStatus,
        RequestStatus toStatus,
        RequestActorDto performedBy,
        String remarks,
        Instant at) {
}
