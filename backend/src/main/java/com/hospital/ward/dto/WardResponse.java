package com.hospital.ward.dto;

import com.hospital.ward.enums.WardType;
import java.time.Instant;
import java.util.UUID;

public record WardResponse(
    UUID id,
    String code,
    String name,
    WardType type,
    Integer floorNumber,
    boolean active,
    Instant createdAt
) {}