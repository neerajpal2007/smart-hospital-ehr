package com.hospital.billing.dto;

import com.hospital.billing.enums.InvoiceStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record InvoiceResponse(
    UUID id,
    String invoiceNumber,
    UUID patientId,
    String patientName,
    String medicalRecordNumber,
    List<InvoiceItemResponse> items,
    BigDecimal subtotal,
    BigDecimal discountAmount,
    BigDecimal taxRate,
    BigDecimal taxAmount,
    BigDecimal totalAmount,
    BigDecimal paidAmount,
    BigDecimal balanceDue,
    LocalDate issueDate,
    LocalDate dueDate,
    InvoiceStatus status,
    Instant createdAt
) {}