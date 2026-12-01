package com.hospital.clinical.lab.dto;

import jakarta.validation.constraints.Size;

public record LabReviewRequest(
    @Size(max = 1000) String reviewNotes
) {}
