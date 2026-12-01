
package com.hospital.doctor.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record DoctorResponse(
    UUID id,
    UUID userId,
    String username,
    String email,
    String firstName,
    String lastName,
    UUID departmentId,
    String departmentName,
    String licenseNumber,
    String specialization,
    Integer yearsOfExperience,
    String qualification,
    BigDecimal consultationFee,
    boolean active,
    Instant createdAt,
    Instant updatedAt
) {}
