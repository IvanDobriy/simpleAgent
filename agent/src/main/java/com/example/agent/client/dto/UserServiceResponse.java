package com.example.agent.client.dto;

import java.time.Instant;

public record UserServiceResponse(Long id, ServiceResponse service, Instant assignedAt,
                                  Instant removedAt, boolean active) {
}
