package com.hospital.quality.dto;

import com.hospital.quality.enums.QualityRuleCategory;
import com.hospital.quality.enums.QualityRuleSeverity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record QualityRuleRequest(

    @NotBlank
    @Size(max = 150)
    String name,

    @Size(max = 500)
    String description,

    @NotNull
    QualityRuleCategory category,

    @NotNull
    QualityRuleSeverity severity,

    @NotBlank
    @Pattern(regexp = "PATIENT|DIAGNOSIS|OBSERVATION")
    String resourceType,

    boolean enabled

) {
}
