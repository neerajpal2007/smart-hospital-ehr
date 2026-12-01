package com.hospital.clinical.allergy.dto;

import com.hospital.clinical.allergy.enums.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record AllergyResponse(
    UUID id,
    UUID patientId,
    String allergen,
    AllergyCategory category,
    String reaction,
    AllergySeverity severity,
    AllergyStatus status,
    LocalDate onsetDate,
    String notes,
    String recordedBy,
    String verifiedBy,
    Instant createdAt,
    Instant verifiedAt
) {}
