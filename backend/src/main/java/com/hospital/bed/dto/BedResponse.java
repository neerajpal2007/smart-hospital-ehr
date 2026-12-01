package com.hospital.bed.dto;

import com.hospital.bed.enums.BedStatus;
import java.time.Instant;
import java.util.UUID;

public record BedResponse(
    UUID id,
    UUID wardId,
    String wardName,
    String bedNumber,
    BedStatus status,
    Instant createdAt
) {}