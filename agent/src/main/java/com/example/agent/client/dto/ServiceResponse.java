package com.example.agent.client.dto;

import java.time.Instant;

public record ServiceResponse(Long id, String code, String name, String description, boolean active,
                              Instant createdAt) {
}
