package com.example.agent.client.dto;

import java.time.Instant;
import java.util.List;

public record UserResponse(Long id, String username, String email, String status,
                           List<UserServiceResponse> services, Instant createdAt, Instant updatedAt) {
}
