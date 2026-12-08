package com.hospital.audit.dto;

import java.time.Instant;
import java.util.UUID;

public record AuditLogResponse(
    UUID id,
    String actorUsername,
    String action,
    String resource,
    String resourcePath,
    String httpMethod,
    int httpStatus,
    String ipAddress,
    String userAgent,
    long durationMs,
    Instant createdAt
) {}
