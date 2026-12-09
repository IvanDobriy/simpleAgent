package com.example.userapi.service;

import com.example.userapi.dto.UserServiceResponse;
import com.example.userapi.entity.AuditAction;
import com.example.userapi.entity.Service;
import com.example.userapi.entity.User;
import com.example.userapi.exception.ServiceAlreadyAssignedException;
import com.example.userapi.exception.ServiceInactiveException;
import com.example.userapi.exception.ServiceNotAssignedException;
import com.example.userapi.repository.UserServiceRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class UserServiceAssignmentService {
    private final UserService users;
    private final ServiceCatalogService catalog;
    private final UserServiceRepository assignments;
    private final AuditService audit;

    public UserServiceAssignmentService(UserService users, ServiceCatalogService catalog,
                                        UserServiceRepository assignments, AuditService audit) {
        this.users = users;
        this.catalog = catalog;
        this.assignments = assignments;
        this.audit = audit;
    }

    public List<UserServiceResponse> list(Long userId) {
        users.requireUser(userId);
        return assignments.findActiveByUserId(userId).stream().map(UserServiceResponse::from).toList();
    }

    @Transactional
    public UserServiceResponse assign(Long userId, Long serviceId) {
        User user = users.requireUser(userId);
        Service service = catalog.requireService(serviceId);
        if (!service.isActive()) {
            throw new ServiceInactiveException("Service is inactive: " + service.getCode());
        }
        if (assignments.findByUserIdAndServiceIdAndActiveTrue(userId, serviceId).isPresent()) {
            throw new ServiceAlreadyAssignedException("Service is already assigned: " + service.getCode());
        }
        Instant now = Instant.now();
        var assignment = assignments.save(new com.example.userapi.entity.UserService(user, service, now));
        audit.record(user, AuditAction.SERVICE_ADDED, now, service.getCode());
        return UserServiceResponse.from(assignment);
    }

    @Transactional
    public void remove(Long userId, Long serviceId) {
        var assignment = assignments.findByUserIdAndServiceIdAndActiveTrue(userId, serviceId)
                .orElseThrow(() -> new ServiceNotAssignedException("Active service assignment not found"));
        Instant now = Instant.now();
        assignment.remove(now);
        audit.record(assignment.getUser(), AuditAction.SERVICE_REMOVED, now, assignment.getService().getCode());
    }
}
