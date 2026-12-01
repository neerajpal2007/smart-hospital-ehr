package com.hospital.clinical.prescription.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record PrescriptionCreateRequest(
    @NotEmpty @Size(max = 30) List<@Valid PrescriptionItemRequest> items,
    @Size(max = 2000) String notes
) {}
