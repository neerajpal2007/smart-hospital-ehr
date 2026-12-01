package com.hospital.clinical.lab.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LabTestRequest(
    @NotBlank @Size(max = 180) String testName,
    @NotBlank @Size(max = 100) String specimen
) {}
