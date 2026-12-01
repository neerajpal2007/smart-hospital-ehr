package com.hospital.clinical.observation.controller;

import com.hospital.clinical.observation.dto.*;
import com.hospital.clinical.observation.service.ObservationService;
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
public class ObservationController {

    private final ObservationService observationService;

    @PostMapping("/encounters/{encounterId}/observations")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('DOCTOR')")
    public ObservationResponse create(
            @PathVariable UUID encounterId,
            @Valid @RequestBody ObservationCreateRequest request,
            Authentication authentication) {

        return observationService.create(
            encounterId, request, authentication.getName()
        );
    }

    @GetMapping("/encounters/{encounterId}/observations")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPTIONIST')")
    public List<ObservationResponse> getByEncounter(
            @PathVariable UUID encounterId) {

        return observationService.getByEncounter(encounterId);
    }

    @GetMapping("/observations/me")
    @PreAuthorize("hasRole('PATIENT')")
    public List<ObservationResponse> getMyObservations(
            Authentication authentication) {

        return observationService.getMyObservations(authentication.getName());
    }
}