package com.example.userapi.dto;

import com.example.userapi.entity.UserService;
import java.time.Instant;

public record UserServiceResponse(Long id, ServiceResponse service, Instant assignedAt,
                                  Instant removedAt, boolean active) {
    public static UserServiceResponse from(UserService assignment) {
        return new UserServiceResponse(assignment.getId(), ServiceResponse.from(assignment.getService()),
                assignment.getAssignedAt(), assignment.getRemovedAt(), assignment.isActive());
    }
}
