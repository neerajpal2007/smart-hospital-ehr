package com.hospital.audit.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_audit_created_at", columnList = "created_at"),
    @Index(name = "idx_audit_actor", columnList = "actor_username"),
    @Index(name = "idx_audit_resource", columnList = "resource")
})
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "actor_username", length = 120)
    private String actorUsername;

    @Column(nullable = false, length = 20)
    private String action;

    @Column(nullable = false, length = 120)
    private String resource;

    @Column(name = "resource_path", nullable = false, length = 500)
    private String resourcePath;

    @Column(name = "http_method", nullable = false, length = 10)
    private String httpMethod;

    @Column(name = "http_status", nullable = false)
    private int httpStatus;

    @Column(name = "ip_address", length = 64)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "duration_ms", nullable = false)
    private long durationMs;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected AuditLog() {}

    public AuditLog(String actorUsername, String action, String resource,
            String resourcePath, String httpMethod, int httpStatus,
            String ipAddress, String userAgent, long durationMs) {
        this.actorUsername = actorUsername;
        this.action = action;
        this.resource = resource;
        this.resourcePath = resourcePath;
        this.httpMethod = httpMethod;
        this.httpStatus = httpStatus;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.durationMs = durationMs;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getActorUsername() { return actorUsername; }
    public String getAction() { return action; }
    public String getResource() { return resource; }
    public String getResourcePath() { return resourcePath; }
    public String getHttpMethod() { return httpMethod; }
    public int getHttpStatus() { return httpStatus; }
    public String getIpAddress() { return ipAddress; }
    public String getUserAgent() { return userAgent; }
    public long getDurationMs() { return durationMs; }
    public Instant getCreatedAt() { return createdAt; }
}
