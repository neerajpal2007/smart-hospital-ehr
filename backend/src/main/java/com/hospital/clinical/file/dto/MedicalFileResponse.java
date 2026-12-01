package com.hospital.clinical.file.dto;

import com.hospital.clinical.file.enums.MedicalFileCategory;
import java.time.Instant;
import java.util.UUID;

public record MedicalFileResponse(
    UUID id,
    UUID patientId,
    UUID encounterId,
    String originalFileName,
    String contentType,
    long fileSize,
    MedicalFileCategory category,
    String description,
    String uploadedBy,
    Instant uploadedAt
) {}
