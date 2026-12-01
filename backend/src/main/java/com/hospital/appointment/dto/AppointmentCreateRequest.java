
package com.hospital.appointment.dto;

import jakarta.validation.constraints.*;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AppointmentCreateRequest(

    UUID patientId,

    @NotNull
    UUID doctorId,

    @NotNull
    OffsetDateTime startAt,

    @NotNull
    @Min(15)
    @Max(120)
    Integer durationMinutes,

    @Size(max = 1000)
    String reason
) {}
