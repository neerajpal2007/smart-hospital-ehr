
package com.hospital.appointment.controller;

import com.hospital.appointment.dto.*;
import com.hospital.appointment.service.AppointmentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService service;

    public AppointmentController(AppointmentService service) {
        this.service = service;
    }

    // Patient books for themselves.
    @PostMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse bookForSelf(
        @Valid @RequestBody AppointmentCreateRequest request,
        @AuthenticationPrincipal UserDetails user
    ) {
        return service.bookForSelf(request, user.getUsername());
    }

    // Receptionist or admin books for a patient.
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse bookForPatient(
        @Valid @RequestBody AppointmentCreateRequest request
    ) {
        return service.bookForPatient(request);
    }

    // Patient views their own appointments.
    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public List<AppointmentResponse> getMyAppointments(
        @AuthenticationPrincipal UserDetails user
    ) {
        return service.getMyAppointments(user.getUsername());
    }

    // Doctor views their own appointments.
    @GetMapping("/doctor/me")
    @PreAuthorize("hasRole('DOCTOR')")
    public List<AppointmentResponse> getDoctorAppointments(
        @AuthenticationPrincipal UserDetails user
    ) {
        return service.getDoctorAppointments(user.getUsername());
    }

    // Staff views a doctor's schedule for a time range.
    @GetMapping("/doctor/{doctorId}/schedule")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public List<AppointmentResponse> getDoctorSchedule(
        @PathVariable UUID doctorId,
        @RequestParam OffsetDateTime from,
        @RequestParam OffsetDateTime to
    ) {
        return service.getDoctorSchedule(
            doctorId,
            from.toInstant(),
            to.toInstant()
        );
    }

    // Doctor, receptionist or admin changes appointment status.
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public AppointmentResponse updateStatus(
        @PathVariable UUID id,
        @Valid @RequestBody AppointmentStatusRequest request,
        @AuthenticationPrincipal UserDetails user
    ) {
        boolean doctorAction = user.getAuthorities().stream()
            .anyMatch(authority ->
                authority.getAuthority().equals("ROLE_DOCTOR")
            );

        return service.updateStatus(
            id,
            request.status(),
            user.getUsername(),
            doctorAction
        );
    }

    // Patient cancels their own appointment.
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('PATIENT')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelMyAppointment(
        @PathVariable UUID id,
        @AuthenticationPrincipal UserDetails user
    ) {
        service.cancelMyAppointment(id, user.getUsername());
    }
}
