package com.hospital.billing.controller;

import com.hospital.billing.dto.*;
import com.hospital.billing.service.BillingService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/billing/invoices")
public class InvoiceController {

    private final BillingService billingService;

    public InvoiceController(BillingService billingService) {
        this.billingService = billingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public InvoiceResponse create(
        @Valid @RequestBody InvoiceCreateRequest request
    ) {
        return billingService.createInvoice(request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public List<InvoiceResponse> getAll() {
        return billingService.getAllInvoices();
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public List<InvoiceResponse> getMyInvoices(
        Authentication authentication
    ) {
        return billingService.getMyInvoices(authentication.getName());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public InvoiceResponse getById(@PathVariable UUID id) {
        return billingService.getInvoice(id);
    }
}