package com.example.userapi.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "INTEGER")
    private Long id;
    private String username;

    private String email;

    private String passwordHash;

    @Enumerated(EnumType.STRING)
    private UserStatus status;

    @Convert(converter = SqliteTimestampConverter.class)
    @Column(columnDefinition = "TIMESTAMP")
    private Instant createdAt;

    @Convert(converter = SqliteTimestampConverter.class)
    @Column(columnDefinition = "TIMESTAMP")
    private Instant updatedAt;

    protected User() {
    }

    public User(String username, String email, String passwordHash, Instant now) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        status = UserStatus.ACTIVE;
        createdAt = now;
        updatedAt = now;
    }

    public void changeStatus(UserStatus status, Instant now) {
        this.status = status;
        updatedAt = now;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public UserStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
