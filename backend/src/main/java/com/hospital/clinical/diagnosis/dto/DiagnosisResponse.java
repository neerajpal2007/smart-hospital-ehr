package com.hospital.clinical.diagnosis.dto;

import com.hospital.clinical.diagnosis.enums.DiagnosisStatus;
import com.hospital.clinical.diagnosis.enums.DiagnosisType;

import java.time.Instant;
import java.util.UUID;

public record DiagnosisResponse(
    UUID id,
    UUID encounterId,
    String codeSystem,
    String code,
    String displayName,
    DiagnosisType type,
    DiagnosisStatus status,
    String notes,
    Instant recordedAt
) {}