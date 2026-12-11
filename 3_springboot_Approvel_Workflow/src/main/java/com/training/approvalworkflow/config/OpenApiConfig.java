package com.training.approvalworkflow.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Approval Workflow API",
        version = "1.0",
        description = "Approval workflow REST API (no login). Send the acting user's id in the X-User-Id header for /api/requests endpoints."
))
public class OpenApiConfig {
}
