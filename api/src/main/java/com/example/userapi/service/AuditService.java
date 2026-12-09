package com.example.userapi.service;

import com.example.userapi.dto.AuditLogResponse;
import com.example.userapi.entity.AuditAction;
import com.example.userapi.entity.AuditLog;
import com.example.userapi.entity.User;
import com.example.userapi.exception.UserNotFoundException;
import com.example.userapi.repository.AuditLogRepository;
import com.example.userapi.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AuditService {
    private final AuditLogRepository logs;
    private final UserRepository users;

    public AuditService(AuditLogRepository logs, UserRepository users) {
        this.logs = logs;
        this.users = users;
    }

    @Transactional
    public void record(User user, AuditAction action, Instant timestamp, String details) {
        logs.save(new AuditLog(user, action, timestamp, details));
    }

    public List<AuditLogResponse> forUser(Long userId) {
        if (!users.existsById(userId)) {
            throw new UserNotFoundException("User not found: " + userId);
        }
        return logs.findByUserIdOrderByTimestampDescIdDesc(userId).stream().map(AuditLogResponse::from).toList();
    }

    public Page<AuditLogResponse> list(Long userId, AuditAction action, Pageable pageable) {
        if (userId != null && action != null) {
            return logs.findByUserIdAndAction(userId, action, pageable).map(AuditLogResponse::from);
        }
        if (userId != null) {
            return logs.findByUserId(userId, pageable).map(AuditLogResponse::from);
        }
        if (action != null) {
            return logs.findByAction(action, pageable).map(AuditLogResponse::from);
        }
        return logs.findAll(pageable).map(AuditLogResponse::from);
    }
}
