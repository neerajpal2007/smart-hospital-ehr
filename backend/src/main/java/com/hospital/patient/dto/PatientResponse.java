
package com.hospital.patient.dto;

import com.hospital.patient.enums.Gender;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record PatientResponse(
    UUID id,
    String medicalRecordNumber,
    UUID userId,
    String username,
    String email,
    String firstName,
    String lastName,
    LocalDate dateOfBirth,
    Gender gender,
    String phone,
    String address,
    String emergencyContactName,
    String emergencyContactPhone,
    Instant createdAt,
    Instant updatedAt
) {}
