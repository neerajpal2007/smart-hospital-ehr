package com.hospital.bed.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record BedCreateRequest(
    @NotNull UUID wardId,

    @NotBlank
    @Size(max = 30)
    String bedNumber
) {}