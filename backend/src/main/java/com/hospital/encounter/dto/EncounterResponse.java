package com.hospital.encounter.dto;

import com.hospital.encounter.enums.EncounterStatus;
import com.hospital.encounter.enums.EncounterType;

import java.time.Instant;
import java.util.UUID;

public record EncounterResponse(
    UUID id,
    UUID patientId,
    String patientName,
    String medicalRecordNumber,
    UUID doctorId,
    String doctorName,
    EncounterType type,
    EncounterStatus status,
    String chiefComplaint,
    String clinicalNotes,
    Instant startedAt,
    Instant endedAt
) {}