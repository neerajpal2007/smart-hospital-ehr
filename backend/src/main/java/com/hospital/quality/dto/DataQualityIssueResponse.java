package com.hospital.quality.dto;

import java.time.Instant;
import java.util.UUID;

public record DataQualityIssueResponse(
    UUID id,
    String resourceType,
    String resourceId,
    String ruleCode,
    String severity,
    String description,
    Instant detectedAt
) {}
