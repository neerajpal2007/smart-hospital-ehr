package com.hospital.admission.controller;

import com.hospital.admission.dto.*;
import com.hospital.admission.service.AdmissionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admissions")
public class AdmissionController {

    private final AdmissionService admissionService;

    public AdmissionController(AdmissionService admissionService) {
        this.admissionService = admissionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public AdmissionResponse admit(
        @Valid @RequestBody AdmissionCreateRequest request
    ) {
        return admissionService.admit(request);
    }

    @PostMapping("/{id}/discharge")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPTIONIST')")
    public AdmissionResponse discharge(
        @PathVariable UUID id,
        Authentication authentication
    ) {
        boolean doctorAction = authentication.getAuthorities().stream()
            .anyMatch(authority ->
                authority.getAuthority().equals("ROLE_DOCTOR")
            );

        return admissionService.discharge(
            id,
            authentication.getName(),
            doctorAction
        );
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public List<AdmissionResponse> getMyAdmissions(
        Authentication authentication
    ) {
        return admissionService.getMyAdmissions(authentication.getName());
    }

    @GetMapping("/doctor/me")
    @PreAuthorize("hasRole('DOCTOR')")
    public List<AdmissionResponse> getDoctorAdmissions(
        Authentication authentication
    ) {
        return admissionService.getDoctorAdmissions(authentication.getName());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public List<AdmissionResponse> getAllAdmissions() {
        return admissionService.getAllAdmissions();
    }
}