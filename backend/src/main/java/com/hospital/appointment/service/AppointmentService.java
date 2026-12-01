
package com.hospital.appointment.service;

import com.hospital.appointment.dto.*;
import com.hospital.appointment.entity.Appointment;
import com.hospital.appointment.enums.AppointmentStatus;
import com.hospital.appointment.repository.AppointmentRepository;

import com.hospital.doctor.entity.Doctor;
import com.hospital.doctor.repository.DoctorRepository;

import com.hospital.patient.entity.Patient;
import com.hospital.patient.repository.PatientRepository;

import com.hospital.user.entity.User;
import com.hospital.user.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public AppointmentService(
        AppointmentRepository appointmentRepository,
        PatientRepository patientRepository,
        DoctorRepository doctorRepository,
        UserRepository userRepository
    ) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
    }

    // Patient books an appointment for their own profile.
    @Transactional
    public AppointmentResponse bookForSelf(
        AppointmentCreateRequest request,
        String username
    ) {
        Patient patient = patientRepository
            .findByUser_Username(username)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Patient profile not found"
            ));

        return createAppointment(request, patient.getId());
    }

    // Receptionist or admin books for an existing patient.
    @Transactional
    public AppointmentResponse bookForPatient(
        AppointmentCreateRequest request
    ) {
        if (request.patientId() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "patientId is required"
            );
        }

        return createAppointment(request, request.patientId());
    }

    private AppointmentResponse createAppointment(
        AppointmentCreateRequest request,
        UUID patientId
    ) {
        Instant start = request.startAt().toInstant();
        Instant end = start.plus(
            Duration.ofMinutes(request.durationMinutes())
        );

        if (!start.isAfter(Instant.now())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Appointment must be scheduled in the future"
            );
        }

        // Lock order is always doctor first, then patient.
        Doctor doctor = doctorRepository.findByIdForUpdate(
            request.doctorId()
        ).orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Doctor not found"
        ));

        Patient patient = patientRepository.findByIdForUpdate(
            patientId
        ).orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Patient not found"
        ));

        if (!doctor.isActive()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Doctor is not active"
            );
        }

        if (!doctor.getDepartment().isActive()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Doctor's department is inactive"
            );
        }

        boolean doctorConflict =
            appointmentRepository.hasDoctorConflict(
                doctor.getId(),
                start,
                end,
                AppointmentStatus.CANCELLED
            );

        if (doctorConflict) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Doctor already has an appointment during this time"
            );
        }

        boolean patientConflict =
            appointmentRepository.hasPatientConflict(
                patient.getId(),
                start,
                end,
                AppointmentStatus.CANCELLED
            );

        if (patientConflict) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Patient already has an appointment during this time"
            );
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setStartAt(start);
        appointment.setEndAt(end);
        appointment.setReason(request.reason());
        appointment.setStatus(AppointmentStatus.REQUESTED);

        return toResponse(appointmentRepository.save(appointment));
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getMyAppointments(String username) {
        Patient patient = patientRepository
            .findByUser_Username(username)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Patient profile not found"
            ));

        return appointmentRepository
            .findAllByPatient_IdOrderByStartAtDesc(patient.getId())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getDoctorAppointments(
        String username
    ) {
        Doctor doctor = doctorRepository
            .findByUser_Username(username)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Doctor profile not found"
            ));

        return appointmentRepository
            .findAllByDoctor_IdOrderByStartAtAsc(doctor.getId())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getDoctorSchedule(
        UUID doctorId,
        Instant from,
        Instant to
    ) {
        if (!to.isAfter(from)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Schedule end must be after schedule start"
            );
        }

        if (!doctorRepository.existsById(doctorId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Doctor not found"
            );
        }

        return appointmentRepository
            .findAllByDoctor_IdAndStartAtBetweenOrderByStartAtAsc(
                doctorId, from, to
            )
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public AppointmentResponse updateStatus(
        UUID appointmentId,
        AppointmentStatus newStatus,
        String username,
        boolean doctorAction
    ) {
        Appointment appointment = appointmentRepository
            .findById(appointmentId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Appointment not found"
            ));

        if (doctorAction &&
            !appointment.getDoctor().getUser().getUsername()
                .equals(username)) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You can only update your own appointments"
            );
        }

        AppointmentStatus current = appointment.getStatus();

        boolean allowed = switch (current) {
            case REQUESTED ->
                newStatus == AppointmentStatus.CONFIRMED ||
                newStatus == AppointmentStatus.CANCELLED;

            case CONFIRMED ->
                newStatus == AppointmentStatus.COMPLETED ||
                newStatus == AppointmentStatus.CANCELLED ||
                newStatus == AppointmentStatus.NO_SHOW;

            case CANCELLED, COMPLETED, NO_SHOW -> false;
        };

        if (!allowed) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid appointment status transition"
            );
        }

        appointment.setStatus(newStatus);

        return toResponse(appointmentRepository.save(appointment));
    }

    @Transactional
    public void cancelMyAppointment(UUID id, String username) {
        Appointment appointment = appointmentRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Appointment not found"
            ));

        if (!appointment.getPatient().getUser().getUsername()
            .equals(username)) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You can only cancel your own appointments"
            );
        }

        if (appointment.getStatus() != AppointmentStatus.REQUESTED &&
            appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "This appointment cannot be cancelled"
            );
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        Patient patient = appointment.getPatient();
        Doctor doctor = appointment.getDoctor();

        User patientUser = patient.getUser();

        return new AppointmentResponse(
            appointment.getId(),
            patient.getId(),
            patient.getFirstName() + " " + patient.getLastName(),
            patient.getMedicalRecordNumber(),
            doctor.getId(),
            doctor.getFirstName() + " " + doctor.getLastName(),
            doctor.getSpecialization(),
            doctor.getDepartment().getName(),
            appointment.getStartAt(),
            appointment.getEndAt(),
            appointment.getReason(),
            appointment.getStatus(),
            appointment.getCreatedAt()
        );
    }
}
