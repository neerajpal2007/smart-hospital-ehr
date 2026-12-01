package com.hospital.ward.dto;

import com.hospital.ward.enums.WardType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record WardCreateRequest(

    @NotBlank
    @Size(max = 30)
    String code,

    @NotBlank
    @Size(max = 100)
    String name,

    @NotNull
    WardType type,

    Integer floorNumber

) {}