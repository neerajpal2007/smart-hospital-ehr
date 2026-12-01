package com.hospital.encounter.controller;

import com.hospital.encounter.dto.*;
import com.hospital.encounter.service.EncounterService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/encounters")
public class EncounterController {

    private final EncounterService encounterService;

    public EncounterController(EncounterService encounterService) {
        this.encounterService = encounterService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('DOCTOR')")
    public EncounterResponse create(
        @Valid @RequestBody EncounterCreateRequest request,
        Authentication authentication
    ) {
        return encounterService.create(request, authentication.getName());
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    public EncounterResponse update(
        @PathVariable UUID id,
        @Valid @RequestBody EncounterUpdateRequest request,
        Authentication authentication
    ) {
        return encounterService.update(id, request, authentication.getName());
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasRole('DOCTOR')")
    public EncounterResponse complete(
        @PathVariable UUID id,
        Authentication authentication
    ) {
        return encounterService.complete(id, authentication.getName());
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public List<EncounterResponse> getMyEncounters(
        Authentication authentication
    ) {
        return encounterService.getMyEncounters(authentication.getName());
    }

    @GetMapping("/doctor/me")
    @PreAuthorize("hasRole('DOCTOR')")
    public List<EncounterResponse> getDoctorEncounters(
        Authentication authentication
    ) {
        return encounterService.getDoctorEncounters(authentication.getName());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public List<EncounterResponse> getAll() {
        return encounterService.getAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','DOCTOR')")
    public EncounterResponse getById(@PathVariable UUID id) {
        return encounterService.getById(id);
    }
}