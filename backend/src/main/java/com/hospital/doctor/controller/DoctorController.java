
package com.hospital.doctor.controller;

import com.hospital.doctor.dto.*;
import com.hospital.doctor.service.DoctorService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/doctors")
public class DoctorController {

    private final DoctorService service;

    public DoctorController(DoctorService service) {
        this.service = service;
    }

    // Only administrators can create doctor accounts.
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public DoctorResponse create(
        @Valid @RequestBody DoctorCreateRequest request
    ) {
        return service.create(request);
    }

    // Staff and patients can browse active doctors.
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RECEPTIONIST', 'PATIENT')")
    public List<DoctorResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RECEPTIONIST', 'PATIENT')")
    public DoctorResponse getById(@PathVariable UUID id) {
        return service.getById(id);
    }

    @GetMapping("/department/{departmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RECEPTIONIST', 'PATIENT')")
    public List<DoctorResponse> getByDepartment(
        @PathVariable UUID departmentId
    ) {
        return service.getByDepartment(departmentId);
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RECEPTIONIST', 'PATIENT')")
    public List<DoctorResponse> search(
        @RequestParam String specialization
    ) {
        return service.searchBySpecialization(specialization);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DoctorResponse update(
        @PathVariable UUID id,
        @Valid @RequestBody DoctorUpdateRequest request
    ) {
        return service.update(id, request);
    }
}
