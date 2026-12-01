package com.hospital.billing.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record InvoiceCreateRequest(

    @NotNull
    UUID patientId,

    @NotEmpty
    @Size(max = 100)
    List<@Valid InvoiceItemRequest> items,

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 10, fraction = 2)
    BigDecimal discountAmount,

    @NotNull
    @DecimalMin("0.00")
    @DecimalMax("100.00")
    @Digits(integer = 3, fraction = 2)
    BigDecimal taxRate,

    LocalDate dueDate

) {}