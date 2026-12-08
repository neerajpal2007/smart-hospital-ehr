package com.hospital.patient.controller;

import com.hospital.patient.dto.*;
import com.hospital.patient.service.PatientService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    // Patient creates their own profile after registration.
    @PostMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @ResponseStatus(HttpStatus.CREATED)
    public PatientResponse createMyProfile(
        @Valid @RequestBody PatientCreateRequest request,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return patientService.createForCurrentUser(
            request,
            userDetails.getUsername()
        );
    }

    // Patient views their own profile.
    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public PatientResponse getMyProfile(
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return patientService.getMyProfile(userDetails.getUsername());
    }

    // Staff creates a profile for an existing patient account.
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @ResponseStatus(HttpStatus.CREATED)
    public PatientResponse createPatient(
        @Valid @RequestBody PatientCreateRequest request
    ) {
        return patientService.createForUser(request);
    }

    // Staff views a patient by ID.
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RECEPTIONIST')")
    public PatientResponse getPatient(@PathVariable UUID id) {
        return patientService.getById(id);
    }

    // Staff updates a patient profile.
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public PatientResponse updatePatient(
        @PathVariable UUID id,
        @Valid @RequestBody PatientUpdateRequest request
    ) {
        return patientService.update(id, request);
    }
}
