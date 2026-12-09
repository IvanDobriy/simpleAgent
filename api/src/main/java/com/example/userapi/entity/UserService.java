package com.example.userapi.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_services")
public class UserService {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "INTEGER")
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", columnDefinition = "INTEGER")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", columnDefinition = "INTEGER")
    private Service service;

    @Convert(converter = SqliteTimestampConverter.class)
    @Column(columnDefinition = "TIMESTAMP")
    private Instant assignedAt;

    @Convert(converter = SqliteTimestampConverter.class)
    @Column(columnDefinition = "TIMESTAMP")
    private Instant removedAt;

    @Convert(converter = org.hibernate.type.NumericBooleanConverter.class)
    private boolean active;

    protected UserService() {
    }

    public UserService(User user, Service service, Instant now) {
        this.user = user;
        this.service = service;
        assignedAt = now;
        active = true;
    }

    public void remove(Instant now) {
        removedAt = now;
        active = false;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Service getService() {
        return service;
    }

    public Instant getAssignedAt() {
        return assignedAt;
    }

    public Instant getRemovedAt() {
        return removedAt;
    }

    public boolean isActive() {
        return active;
    }
}
