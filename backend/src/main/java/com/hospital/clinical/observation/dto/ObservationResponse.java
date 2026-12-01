package com.hospital.clinical.observation.dto;

import com.hospital.clinical.observation.enums.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ObservationResponse(
    UUID id,
    UUID encounterId,
    ObservationType type,
    BigDecimal value,
    String unit,
    ObservationSource source,
    String notes,
    Instant measuredAt
) {}