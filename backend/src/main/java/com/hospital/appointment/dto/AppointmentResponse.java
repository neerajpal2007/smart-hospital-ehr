
package com.hospital.appointment.dto;

import com.hospital.appointment.enums.AppointmentStatus;

import java.time.Instant;
import java.util.UUID;

public record AppointmentResponse(
    UUID id,
    UUID patientId,
    String patientName,
    String patientMrn,
    UUID doctorId,
    String doctorName,
    String specialization,
    String departmentName,
    Instant startAt,
    Instant endAt,
    String reason,
    AppointmentStatus status,
    Instant createdAt
) {}
