package com.example.userapi.dto;

import com.example.userapi.entity.Service;
import java.time.Instant;

public record ServiceResponse(Long id, String code, String name, String description, boolean active,
                              Instant createdAt) {
    public static ServiceResponse from(Service service) {
        return new ServiceResponse(service.getId(), service.getCode(), service.getName(),
                service.getDescription(), service.isActive(), service.getCreatedAt());
    }
}
