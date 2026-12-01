
package com.hospital.appointment.dto;

import com.hospital.appointment.enums.AppointmentStatus;
import jakarta.validation.constraints.NotNull;

public record AppointmentStatusRequest(
    @NotNull AppointmentStatus status
) {}
