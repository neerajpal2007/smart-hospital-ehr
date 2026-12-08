package com.hospital.quality.dto;

import java.time.Instant;
import java.util.List;

public record MissingDataAnalysisResponse(
    Instant generatedAt,
    long totalRecordsAssessed,
    long totalMissingValues,
    List<MissingDataFieldStatistic> fields,
    String missingnessInterpretation
) {
}
