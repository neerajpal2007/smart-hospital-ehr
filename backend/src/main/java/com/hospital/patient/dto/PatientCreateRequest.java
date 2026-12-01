
package com.hospital.patient.dto;

import com.hospital.patient.enums.Gender;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.UUID;

public record PatientCreateRequest(

    // Required for staff-created profiles.
    // Ignored when the patient creates their own profile.
    UUID userId,

    @NotBlank
    @Size(max = 80)
    String firstName,

    @NotBlank
    @Size(max = 80)
    String lastName,

    @Past
    LocalDate dateOfBirth,

    Gender gender,

    @Pattern(regexp = "^[0-9+()\\- ]{7,20}$")
    String phone,

    @Size(max = 255)
    String address,

    @Size(max = 120)
    String emergencyContactName,

    @Pattern(regexp = "^[0-9+()\\- ]{7,20}$")
    String emergencyContactPhone
) {}
