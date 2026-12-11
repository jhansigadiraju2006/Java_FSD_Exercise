package com.training.approvalworkflow.dto;

import com.training.approvalworkflow.enums.RequestCategory;
import com.training.approvalworkflow.enums.RequestPriority;
import com.training.approvalworkflow.enums.RequestStatus;

public record RequestSearchDto(
        RequestStatus status,
        RequestPriority priority,
        RequestCategory category,
        String createdByUserId,
        String assignedReviewerId,
        Integer page,
        Integer size) {
}
