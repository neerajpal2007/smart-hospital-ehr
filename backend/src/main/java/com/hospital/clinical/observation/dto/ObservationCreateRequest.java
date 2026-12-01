package com.hospital.clinical.observation.dto;

import com.hospital.clinical.observation.enums.ObservationType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;

public record ObservationCreateRequest(

    @NotNull
    ObservationType type,

    @NotNull
    @DecimalMin("0.0")
    @Digits(integer = 9, fraction = 3)
    BigDecimal value,

    @NotBlank
    @Size(max = 30)
    String unit,

    @Size(max = 5000)
    String notes,

    Instant measuredAt
) {}