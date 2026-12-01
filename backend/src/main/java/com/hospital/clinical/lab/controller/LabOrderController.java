package com.hospital.clinical.lab.controller;

import com.hospital.clinical.lab.dto.*;
import com.hospital.clinical.lab.service.LabOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class LabOrderController {
    private final LabOrderService labOrderService;

    @PostMapping("/encounters/{encounterId}/lab-orders")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('DOCTOR')")
    public LabOrderResponse create(
            @PathVariable UUID encounterId,
            @Valid @RequestBody LabOrderCreateRequest request,
            Authentication authentication) {
        return labOrderService.create(encounterId, request, authentication.getName());
    }

    @GetMapping("/encounters/{encounterId}/lab-orders")
    @PreAuthorize("hasRole('DOCTOR')")
    public List<LabOrderResponse> getForEncounter(
            @PathVariable UUID encounterId, Authentication authentication) {
        return labOrderService.getForEncounter(encounterId, authentication.getName());
    }

    @GetMapping("/lab-orders/me")
    @PreAuthorize("hasRole('PATIENT')")
    public List<LabOrderResponse> getMine(Authentication authentication) {
        return labOrderService.getMine(authentication.getName());
    }

    @PatchMapping("/lab-orders/{orderId}/sample-collected")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public LabOrderResponse markSampleCollected(@PathVariable UUID orderId) {
        return labOrderService.markSampleCollected(orderId);
    }

    @PatchMapping("/lab-orders/{orderId}/tests/{testId}/result")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public LabOrderResponse recordResult(
            @PathVariable UUID orderId,
            @PathVariable UUID testId,
            @Valid @RequestBody LabResultUpdateRequest request) {
        return labOrderService.recordResult(orderId, testId, request);
    }

    @PatchMapping("/lab-orders/{orderId}/review")
    @PreAuthorize("hasRole('DOCTOR')")
    public LabOrderResponse review(
            @PathVariable UUID orderId,
            @Valid @RequestBody LabReviewRequest request,
            Authentication authentication) {
        return labOrderService.review(orderId, request, authentication.getName());
    }
}
