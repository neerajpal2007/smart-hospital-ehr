package com.hospital.quality.dto;

import com.hospital.quality.enums.DuplicateReviewStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DuplicateReviewDecisionRequest(
    @NotNull DuplicateReviewStatus status,
    @Size(max = 1000) String decisionNote
) {
}
