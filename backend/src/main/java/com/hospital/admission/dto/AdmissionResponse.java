package com.hospital.admission.dto;

import com.hospital.admission.enums.AdmissionStatus;

import java.time.Instant;
import java.util.UUID;

public record AdmissionResponse(
    UUID id,
    UUID patientId,
    String patientName,
    String medicalRecordNumber,
    UUID doctorId,
    String doctorName,
    UUID wardId,
    String wardName,
    UUID bedId,
    String bedNumber,
    Instant admissionDateTime,
    Instant dischargeDateTime,
    String admissionReason,
    String diagnosisSummary,
    AdmissionStatus status,
    Instant createdAt
) {}