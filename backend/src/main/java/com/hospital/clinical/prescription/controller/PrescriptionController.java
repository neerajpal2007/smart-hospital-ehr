package com.hospital.clinical.prescription.controller;

import com.hospital.clinical.prescription.dto.*;
import com.hospital.clinical.prescription.service.PrescriptionService;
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
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    @PostMapping("/encounters/{encounterId}/prescriptions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('DOCTOR')")
    public PrescriptionResponse create(
            @PathVariable UUID encounterId,
            @Valid @RequestBody PrescriptionCreateRequest request,
            Authentication authentication) {
        return prescriptionService.create(encounterId, request, authentication.getName());
    }

    @GetMapping("/prescriptions/me")
    @PreAuthorize("hasRole('PATIENT')")
    public List<PrescriptionResponse> getMine(Authentication authentication) {
        return prescriptionService.getMine(authentication.getName());
    }

    @GetMapping("/encounters/{encounterId}/prescriptions")
    @PreAuthorize("hasRole('DOCTOR')")
    public List<PrescriptionResponse> getForEncounter(
            @PathVariable UUID encounterId,
            Authentication authentication) {
        return prescriptionService.getForEncounter(encounterId, authentication.getName());
    }

    @PatchMapping("/prescriptions/{prescriptionId}/cancel")
    @PreAuthorize("hasRole('DOCTOR')")
    public PrescriptionResponse cancel(
            @PathVariable UUID prescriptionId,
            @Valid @RequestBody PrescriptionCancelRequest request,
            Authentication authentication) {
        return prescriptionService.cancel(prescriptionId, request, authentication.getName());
    }
}
