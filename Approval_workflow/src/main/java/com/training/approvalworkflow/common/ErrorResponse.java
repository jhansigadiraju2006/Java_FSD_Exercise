package com.training.approvalworkflow.common;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(
        boolean success,
        String message,
        int status,
        String path,
        Instant timestamp,
        Map<String, String> fieldErrors
) {}
