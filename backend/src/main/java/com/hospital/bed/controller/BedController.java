package com.hospital.bed.controller;

import com.hospital.bed.dto.*;
import com.hospital.bed.service.BedService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/beds")
public class BedController {

    private final BedService bedService;

    public BedController(BedService bedService) {
        this.bedService = bedService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public BedResponse create(@Valid @RequestBody BedCreateRequest request) {
        return bedService.create(request);
    }

    @GetMapping("/ward/{wardId}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPTIONIST')")
    public List<BedResponse> getByWard(@PathVariable UUID wardId) {
        return bedService.getByWard(wardId);
    }

    @PatchMapping("/{bedId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public BedResponse updateStatus(
        @PathVariable UUID bedId,
        @Valid @RequestBody BedStatusRequest request
    ) {
        return bedService.updateStatus(bedId, request.status());
    }
}