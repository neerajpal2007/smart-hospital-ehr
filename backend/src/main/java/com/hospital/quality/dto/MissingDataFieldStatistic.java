package com.hospital.quality.dto;

import java.math.BigDecimal;

public record MissingDataFieldStatistic(
    String resourceType,
    String fieldName,
    long totalRecords,
    long missingRecords,
    BigDecimal missingPercentage
) {
}
