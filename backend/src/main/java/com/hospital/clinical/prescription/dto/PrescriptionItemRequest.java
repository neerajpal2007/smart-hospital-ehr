package com.hospital.clinical.prescription.dto;

import com.hospital.clinical.prescription.enums.MedicationRoute;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PrescriptionItemRequest(
    @NotBlank @Size(max = 180) String medicationName,
    @Size(max = 100) String strength,
    @NotBlank @Size(max = 255) String doseInstruction,
    @NotNull MedicationRoute route,
    @NotBlank @Size(max = 120) String frequency,
    @NotNull @Min(1) @Max(365) Integer durationDays,
    @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal quantity,
    @Size(max = 1000) String instructions
) {}
