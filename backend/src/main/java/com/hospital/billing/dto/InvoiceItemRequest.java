package com.hospital.billing.dto;

import com.hospital.billing.enums.ChargeType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record InvoiceItemRequest(

    @NotNull
    ChargeType chargeType,

    @NotBlank
    @Size(max = 200)
    String description,

    @NotNull
    @Min(1)
    @Max(10000)
    Integer quantity,

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 10, fraction = 2)
    BigDecimal unitPrice

) {}