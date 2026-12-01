package com.hospital.billing.dto;

import com.hospital.billing.enums.PaymentMethod;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PaymentCreateRequest(

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 10, fraction = 2)
    BigDecimal amount,

    @NotNull
    PaymentMethod method,

    @Size(max = 100)
    String referenceNumber

) {}