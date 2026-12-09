package com.example.userapi.dto;

import com.example.userapi.entity.AuditAction;
import com.example.userapi.entity.AuditLog;
import java.time.Instant;

public record AuditLogResponse(Long id, Long userId, AuditAction action, Instant timestamp, String details) {
    public static AuditLogResponse from(AuditLog log) {
        return new AuditLogResponse(log.getId(), log.getUser() == null ? null : log.getUser().getId(),
                log.getAction(), log.getTimestamp(), log.getDetails());
    }
}
