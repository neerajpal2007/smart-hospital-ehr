package com.hospital.clinical.diagnosis.controller;

import com.hospital.clinical.diagnosis.dto.*;
import com.hospital.clinical.diagnosis.service.DiagnosisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class DiagnosisController {

    private final DiagnosisService diagnosisService;
    
    @PostMapping("/encounters/{encounterId}/diagnoses")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('DOCTOR')")
    public DiagnosisResponse create(
            @PathVariable UUID encounterId,
            @Valid @RequestBody DiagnosisCreateRequest request,
            Authentication authentication) {

        return diagnosisService.create(
            encounterId, request, authentication.getName()
        );
    }

    @GetMapping("/encounters/{encounterId}/diagnoses")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPTIONIST')")
    public List<DiagnosisResponse> getByEncounter(
            @PathVariable UUID encounterId) {

        return diagnosisService.getByEncounter(encounterId);
    }

    @GetMapping("/diagnoses/me")
    @PreAuthorize("hasRole('PATIENT')")
    public List<DiagnosisResponse> getMyDiagnoses(
            Authentication authentication) {

        return diagnosisService.getMyDiagnoses(authentication.getName());
    }
}