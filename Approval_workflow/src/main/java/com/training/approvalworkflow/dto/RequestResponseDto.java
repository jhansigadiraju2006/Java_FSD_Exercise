package com.training.approvalworkflow.dto;

import com.training.approvalworkflow.enums.RequestCategory;
import com.training.approvalworkflow.enums.RequestPriority;
import com.training.approvalworkflow.enums.RequestStatus;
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
        RequestActorDto createdBy,
        RequestActorDto assignedReviewer,
        Instant submittedAt,
        SlaResponseDto sla,
        Instant escalatedAt,
        DecisionResponseDto decision,
        Instant closedAt,
        Boolean archived,
        Instant archivedAt,
        Boolean deleted,
        Instant deletedAt,
        List<HistoryEntryResponseDto> history,
        Instant createdAt,
        Instant updatedAt,
        Long version) {
}
