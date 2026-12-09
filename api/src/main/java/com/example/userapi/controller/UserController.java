package com.example.userapi.controller;

import com.example.userapi.dto.RegisterRequest;
import com.example.userapi.dto.UserResponse;
import com.example.userapi.dto.UserServiceResponse;
import com.example.userapi.service.UserService;
import com.example.userapi.service.UserServiceAssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService users;
    private final UserServiceAssignmentService assignments;

    public UserController(UserService users, UserServiceAssignmentService assignments) {
        this.users = users;
        this.assignments = assignments;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return users.register(request);
    }

    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) {
        return users.get(id);
    }

    @GetMapping
    public UserResponse get(@RequestParam String username) {
        return users.get(username);
    }

    @PatchMapping("/{id}/block")
    public UserResponse block(@PathVariable Long id) {
        return users.block(id);
    }

    @PatchMapping("/{id}/unblock")
    public UserResponse unblock(@PathVariable Long id) {
        return users.unblock(id);
    }

    @GetMapping("/{id}/services")
    public List<UserServiceResponse> services(@PathVariable Long id) {
        return assignments.list(id);
    }

    @PostMapping("/{id}/services/{serviceId}")
    @ResponseStatus(HttpStatus.CREATED)
    public UserServiceResponse assign(@PathVariable Long id, @PathVariable Long serviceId) {
        return assignments.assign(id, serviceId);
    }

    @DeleteMapping("/{id}/services/{serviceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long id, @PathVariable Long serviceId) {
        assignments.remove(id, serviceId);
    }
}
