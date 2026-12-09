package com.example.userapi.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_audit_log")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "INTEGER")
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "user_id", columnDefinition = "INTEGER")
    private User user;

    @Enumerated(EnumType.STRING)
    private AuditAction action;

    @Convert(converter = SqliteTimestampConverter.class)
    @Column(columnDefinition = "TIMESTAMP")
    private Instant timestamp;

    private String details;

    protected AuditLog() {
    }

    public AuditLog(User user, AuditAction action, Instant timestamp, String details) {
        this.user = user;
        this.action = action;
        this.timestamp = timestamp;
        this.details = details;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public AuditAction getAction() {
        return action;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public String getDetails() {
        return details;
    }
}
