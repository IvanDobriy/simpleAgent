package com.example.userapi.service;

import com.example.userapi.dto.RegisterRequest;
import com.example.userapi.dto.UserResponse;
import com.example.userapi.dto.UserServiceResponse;
import com.example.userapi.entity.AuditAction;
import com.example.userapi.entity.User;
import com.example.userapi.entity.UserStatus;
import com.example.userapi.exception.InvalidStatusTransitionException;
import com.example.userapi.exception.UserAlreadyExistsException;
import com.example.userapi.exception.UserNotFoundException;
import com.example.userapi.repository.UserRepository;
import com.example.userapi.repository.UserServiceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository users;
    private final UserServiceRepository assignments;
    private final AuditService audit;
    private final BCryptPasswordEncoder passwords;

    public UserService(UserRepository users, UserServiceRepository assignments, AuditService audit,
                       BCryptPasswordEncoder passwords) {
        this.users = users;
        this.assignments = assignments;
        this.audit = audit;
        this.passwords = passwords;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password exceeds 72 UTF-8 bytes");
        }
        if (users.existsByUsernameOrEmail(request.username(), request.email())) {
            throw new UserAlreadyExistsException("Username or email is already in use");
        }
        Instant now = Instant.now();
        User user = users.save(new User(request.username(), request.email(), passwords.encode(request.password()), now));
        audit.record(user, AuditAction.REGISTER, now, null);
        return UserResponse.from(user, List.of());
    }

    public UserResponse get(Long id) {
        return response(requireUser(id));
    }

    public UserResponse get(String username) {
        return response(users.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + username)));
    }

    @Transactional
    public UserResponse block(Long id) {
        return changeStatus(id, UserStatus.BLOCKED, AuditAction.BLOCK);
    }

    @Transactional
    public UserResponse unblock(Long id) {
        return changeStatus(id, UserStatus.ACTIVE, AuditAction.UNBLOCK);
    }

    User requireUser(Long id) {
        return users.findById(id).orElseThrow(() -> new UserNotFoundException("User not found: " + id));
    }

    private UserResponse changeStatus(Long id, UserStatus status, AuditAction action) {
        User user = requireUser(id);
        if (user.getStatus() == status) {
            throw new InvalidStatusTransitionException("User is already " + status);
        }
        Instant now = Instant.now();
        user.changeStatus(status, now);
        audit.record(user, action, now, null);
        return response(user);
    }

    private UserResponse response(User user) {
        return UserResponse.from(user, assignments.findActiveByUserId(user.getId()).stream()
                .map(UserServiceResponse::from)
                .toList());
    }
}
