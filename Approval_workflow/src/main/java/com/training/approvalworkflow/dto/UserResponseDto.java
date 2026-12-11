package com.training.approvalworkflow.dto;

import com.training.approvalworkflow.enums.Role;

public record UserResponseDto(
        String id,
        String name,
        String email,
        Role role,
        boolean active,
        int activeRequestCount) {
}
