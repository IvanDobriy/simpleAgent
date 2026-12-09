package com.example.userapi.controller;

import com.example.userapi.dto.AuditLogResponse;
import com.example.userapi.entity.AuditAction;
import com.example.userapi.service.AuditService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AuditController {
    private final AuditService audit;

    public AuditController(AuditService audit) {
        this.audit = audit;
    }

    @GetMapping("/users/{id}/audit")
    public List<AuditLogResponse> forUser(@PathVariable Long id) {
        return audit.forUser(id);
    }

    @GetMapping("/audit")
    public Page<AuditLogResponse> list(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) AuditAction action,
            @PageableDefault(size = 20, sort = {"timestamp", "id"}, direction = Sort.Direction.DESC)
            Pageable pageable) {
        return audit.list(userId, action, pageable);
    }
}
