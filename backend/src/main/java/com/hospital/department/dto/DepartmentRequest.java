
package com.hospital.department.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartmentRequest(
    @NotBlank
    @Size(max = 100)
    String name,

    @NotBlank
    @Size(max = 20)
    String code,

    @Size(max = 500)
    String description,

    Boolean active
) {}
