package com.hospital.quality.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record DataQualityDashboardResponse(
    boolean assessmentAvailable,
    UUID latestReportId,
    Instant latestAssessedAt,
    long patientsAssessed,
    long diagnosesAssessed,
    long observationsAssessed,
    long issuesFound,
    BigDecimal qualityScore,
    long criticalIssues,
    long highIssues,
    long mediumIssues,
    long lowIssues,
    long duplicateReviewsOpen,
    long duplicateReviewsConfirmed,
    long duplicateReviewsRejected,
    long duplicateReviewsEscalated
) {
}
