package com.hospital.clinical.prescription.dto;

import com.hospital.clinical.prescription.enums.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PrescriptionResponse(
    UUID id,
    UUID patientId,
    UUID encounterId,
    String doctorName,
    PrescriptionStatus status,
    String notes,
    Instant issuedAt,
    Instant cancelledAt,
    String cancellationReason,
    List<PrescriptionItemResponse> items
) {
    public record PrescriptionItemResponse(
        UUID id,
        String medicationName,
        String strength,
        String doseInstruction,
        MedicationRoute route,
        String frequency,
        Integer durationDays,
        BigDecimal quantity,
        String instructions
    ) {}
}
