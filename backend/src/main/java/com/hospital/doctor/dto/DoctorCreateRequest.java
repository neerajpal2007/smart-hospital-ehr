
package com.hospital.doctor.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record DoctorCreateRequest(

    @NotBlank
    @Size(min = 3, max = 50)
    String username,

    @NotBlank
    @Email
    @Size(max = 150)
    String email,

    @NotBlank
    @Size(min = 12, max = 72)
    String temporaryPassword,

    @NotBlank
    @Size(max = 80)
    String firstName,

    @NotBlank
    @Size(max = 80)
    String lastName,

    @NotNull
    UUID departmentId,

    @NotBlank
    @Size(max = 80)
    String licenseNumber,

    @NotBlank
    @Size(max = 120)
    String specialization,

    @Min(0)
    @Max(70)
    Integer yearsOfExperience,

    @Size(max = 255)
    String qualification,

    @DecimalMin("0.00")
    @Digits(integer = 8, fraction = 2)
    BigDecimal consultationFee
) {}
