package com.hospital.encounter.dto;

import com.hospital.encounter.enums.EncounterType;
import jakarta.validation.constraints.*;

import java.util.UUID;

public record EncounterCreateRequest(

    @NotNull
    UUID patientId,

    @NotNull
    EncounterType type,

    @Size(max = 2000)
    String chiefComplaint

) {}