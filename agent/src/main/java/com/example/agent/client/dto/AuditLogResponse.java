package com.example.agent.client.dto;

import java.time.Instant;

public record AuditLogResponse(Long id, Long userId, String action, Instant timestamp, String details) {
}
