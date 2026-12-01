package com.hospital.encounter.dto;

import jakarta.validation.constraints.Size;

public record EncounterUpdateRequest(

    @Size(max = 2000)
    String chiefComplaint,

    @Size(max = 5000)
    String clinicalNotes

) {}