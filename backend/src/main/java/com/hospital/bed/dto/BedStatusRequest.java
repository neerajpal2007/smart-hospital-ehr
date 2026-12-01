package com.hospital.bed.dto;

import com.hospital.bed.enums.BedStatus;
import jakarta.validation.constraints.NotNull;

public record BedStatusRequest(
    @NotNull BedStatus status
) {}