package com.example.userapi.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "service_catalog")
public class Service {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "INTEGER")
    private Long id;
    private String code;

    private String name;

    private String description;

    @Convert(converter = org.hibernate.type.NumericBooleanConverter.class)
    private boolean active;

    @Convert(converter = SqliteTimestampConverter.class)
    @Column(columnDefinition = "TIMESTAMP")
    private Instant createdAt;

    protected Service() {
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
