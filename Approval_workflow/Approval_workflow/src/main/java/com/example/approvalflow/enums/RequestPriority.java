package com.example.approvalflow.enums;

import java.time.Duration;

public enum RequestPriority {
    LOW(Duration.ofHours(72)),
    MEDIUM(Duration.ofHours(48)),
    HIGH(Duration.ofHours(24)),
    CRITICAL(Duration.ofHours(4));

    private final Duration slaWindow;

    RequestPriority(Duration slaWindow) { this.slaWindow = slaWindow; }

    /** Time a reviewer has to act before the request can be escalated. */
    public Duration slaWindow() { return slaWindow; }
}
