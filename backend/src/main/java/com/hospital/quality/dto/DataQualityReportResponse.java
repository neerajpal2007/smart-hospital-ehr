package com.hospital.quality.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record DataQualityReportResponse(
    UUID id,
    Instant assessedAt,
    long patientsAssessed,
    long diagnosesAssessed,
    long observationsAssessed,
    long issuesFound,
    BigDecimal qualityScore
) {}
