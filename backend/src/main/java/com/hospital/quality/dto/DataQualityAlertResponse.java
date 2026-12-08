package com.hospital.quality.dto;

import com.hospital.quality.enums.DataQualityAlertStatus;

import java.time.Instant;
import java.util.UUID;

public record DataQualityAlertResponse(
    UUID id,
    String reportId,
    String severity,
    String title,
    String description,
    DataQualityAlertStatus status,
    Instant createdAt,
    Instant acknowledgedAt,
    String acknowledgedBy
) {}
