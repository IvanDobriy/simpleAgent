package com.example.userapi.dto;

import com.example.userapi.entity.User;
import com.example.userapi.entity.UserStatus;
import java.time.Instant;
import java.util.List;

public record UserResponse(Long id, String username, String email, UserStatus status,
                           List<UserServiceResponse> services, Instant createdAt, Instant updatedAt) {
    public static UserResponse from(User user, List<UserServiceResponse> services) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getStatus(),
                services, user.getCreatedAt(), user.getUpdatedAt());
    }
}
