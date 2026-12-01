package com.hospital.billing.dto;

import com.hospital.billing.enums.PaymentMethod;
import com.hospital.billing.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
    UUID id,
    UUID invoiceId,
    String invoiceNumber,
    BigDecimal amount,
    PaymentMethod method,
    PaymentStatus status,
    String referenceNumber,
    Instant paidAt
) {}