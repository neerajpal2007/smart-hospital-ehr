package com.hospital.clinical.prescription.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PrescriptionCancelRequest(
    @NotBlank @Size(max = 1000) String reason
) {}
