package com.hospital.quality.dto;

import com.hospital.quality.enums.DuplicateReviewStatus;

import java.time.Instant;
import java.util.UUID;

public record DuplicatePatientReviewResponse(
    UUID id,
    UUID patientAId,
    String patientAMrn,
    String patientAName,
    UUID patientBId,
    String patientBMrn,
    String patientBName,
    DuplicateReviewStatus status,
    int detectionCount,
    Instant firstDetectedAt,
    Instant lastDetectedAt,
    String reviewedBy,
    Instant reviewedAt,
    String decisionNote
) {
}
