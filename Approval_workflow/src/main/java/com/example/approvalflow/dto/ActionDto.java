package com.example.approvalflow.dto;

import jakarta.validation.constraints.NotBlank;

/** Generic body for submit / escalate / close / archive: who is acting, plus optional remarks. */
public record ActionDto(
        @NotBlank String actorUserId,
        String remarks
) { }
