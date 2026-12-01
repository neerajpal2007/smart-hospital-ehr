package com.hospital.billing.dto;

import com.hospital.billing.enums.ChargeType;
import java.math.BigDecimal;
import java.util.UUID;

public record InvoiceItemResponse(
    UUID id,
    ChargeType chargeType,
    String description,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal lineTotal
) {}