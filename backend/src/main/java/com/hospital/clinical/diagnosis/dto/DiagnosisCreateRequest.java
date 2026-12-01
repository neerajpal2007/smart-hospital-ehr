package com.hospital.clinical.diagnosis.dto;

import com.hospital.clinical.diagnosis.enums.DiagnosisType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DiagnosisCreateRequest(

    @NotBlank
    @Size(max = 30)
    String codeSystem,

    @NotBlank
    @Size(max = 30)
    String code,

    @NotBlank
    @Size(max = 255)
    String displayName,

    @NotNull
    DiagnosisType type,

    @Size(max = 5000)
    String notes
) {}