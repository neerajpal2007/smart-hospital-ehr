package com.hospital.clinical.allergy.dto;

import com.hospital.clinical.allergy.enums.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record AllergyCreateRequest(
    @NotBlank @Size(max = 160) String allergen,
    @NotNull AllergyCategory category,
    @Size(max = 1000) String reaction,
    @NotNull AllergySeverity severity,
    LocalDate onsetDate,
    @Size(max = 3000) String notes
) {}
