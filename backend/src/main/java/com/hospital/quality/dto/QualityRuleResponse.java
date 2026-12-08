package com.hospital.quality.dto;

import com.hospital.quality.enums.QualityRuleCategory;
import com.hospital.quality.enums.QualityRuleSeverity;

import java.time.Instant;
import java.util.UUID;

public record QualityRuleResponse(
    UUID id,
    String ruleCode,
    String name,
    String description,
    QualityRuleCategory category,
    QualityRuleSeverity severity,
    String resourceType,
    boolean enabled,
    Instant createdAt,
    Instant updatedAt
) {
}
