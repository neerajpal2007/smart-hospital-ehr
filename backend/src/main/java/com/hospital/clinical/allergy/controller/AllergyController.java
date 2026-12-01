package com.hospital.clinical.allergy.controller;

import com.hospital.clinical.allergy.dto.*;
import com.hospital.clinical.allergy.service.AllergyService;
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
public class AllergyController {

    private final AllergyService allergyService;

    @PostMapping("/allergies/me")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('PATIENT')")
    public AllergyResponse reportForSelf(
            @Valid @RequestBody AllergyCreateRequest request,
            Authentication authentication) {
        return allergyService.reportForSelf(request, authentication.getName());
    }

    @GetMapping("/allergies/me")
    @PreAuthorize("hasRole('PATIENT')")
    public List<AllergyResponse> getMine(Authentication authentication) {
        return allergyService.getMine(authentication.getName());
    }

    @PostMapping("/encounters/{encounterId}/allergies")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('DOCTOR')")
    public AllergyResponse recordDuringEncounter(
            @PathVariable UUID encounterId,
            @Valid @RequestBody AllergyCreateRequest request,
            Authentication authentication) {
        return allergyService.recordDuringEncounter(encounterId, request, authentication.getName());
    }


    @GetMapping("/encounters/{encounterId}/allergies")
    @PreAuthorize("hasRole('DOCTOR')")
    public List<AllergyResponse> getForEncounter(
            @PathVariable UUID encounterId,
            Authentication authentication) {
        return allergyService.getForEncounter(encounterId, authentication.getName());
    }

    @PatchMapping("/allergies/{allergyId}/verify")
    @PreAuthorize("hasRole('DOCTOR')")
    public AllergyResponse verify(
            @PathVariable UUID allergyId,
            Authentication authentication) {
        return allergyService.verify(allergyId, authentication.getName());
    }

    @GetMapping("/patients/{patientId}/allergies")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public List<AllergyResponse> getForPatient(@PathVariable UUID patientId) {
        return allergyService.getForPatient(patientId);
    }
}
