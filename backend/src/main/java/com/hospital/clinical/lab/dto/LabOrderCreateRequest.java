package com.hospital.clinical.lab.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record LabOrderCreateRequest(
    @NotEmpty @Size(max = 40) List<@Valid LabTestRequest> tests,
    @Size(max = 1000) String clinicalIndication
) {}
