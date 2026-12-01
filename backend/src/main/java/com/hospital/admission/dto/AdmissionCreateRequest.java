package com.hospital.admission.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record AdmissionCreateRequest(

    @NotNull UUID patientId,

    @NotNull UUID doctorId,

    @NotNull UUID bedId,

    @NotBlank
    @Size(max = 1000)
    String admissionReason,

    @Size(max = 2000)
    String diagnosisSummary

) {}