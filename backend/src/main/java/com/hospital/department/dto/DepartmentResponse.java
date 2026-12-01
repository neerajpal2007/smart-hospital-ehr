
package com.hospital.department.dto;

import java.time.Instant;
import java.util.UUID;

public record DepartmentResponse(
    UUID id,
    String name,
    String code,
    String description,
    boolean active,
    Instant createdAt,
    Instant updatedAt
) {}
