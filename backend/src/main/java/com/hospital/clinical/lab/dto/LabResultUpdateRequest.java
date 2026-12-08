package com.hospital.clinical.lab.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LabResultUpdateRequest(
    @NotBlank @Size(max = 500) String resultValue,
    @Size(max = 80) String unit,
    @Size(max = 180) String referenceRange,
    @Size(max = 30) String abnormalFlag,
    @Size(max = 1500) String resultNotes
) {}
