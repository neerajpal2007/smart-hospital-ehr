package com.hospital.billing.controller;

import com.hospital.billing.dto.*;
import com.hospital.billing.service.BillingService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/billing/invoices/{invoiceId}/payments")
public class PaymentController {

    private final BillingService billingService;

    public PaymentController(BillingService billingService) {
        this.billingService = billingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public PaymentResponse recordPayment(
        @PathVariable UUID invoiceId,
        @Valid @RequestBody PaymentCreateRequest request
    ) {
        return billingService.recordPayment(invoiceId, request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public List<PaymentResponse> getPayments(
        @PathVariable UUID invoiceId
    ) {
        return billingService.getPayments(invoiceId);
    }
}