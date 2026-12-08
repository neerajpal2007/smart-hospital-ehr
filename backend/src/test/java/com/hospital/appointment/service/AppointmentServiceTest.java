package com.hospital.appointment.service;

import com.hospital.appointment.dto.AppointmentCreateRequest;
import com.hospital.appointment.repository.AppointmentRepository;
import com.hospital.doctor.repository.DoctorRepository;
import com.hospital.patient.repository.PatientRepository;
import com.hospital.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {
    @Mock AppointmentRepository appointmentRepository;
    @Mock PatientRepository patientRepository;
    @Mock DoctorRepository doctorRepository;
    @Mock UserRepository userRepository;
    @InjectMocks AppointmentService service;

    @Test
    void bookingRejectsPastAppointmentBeforeDatabaseLocks() {
        var request = new AppointmentCreateRequest(
            UUID.randomUUID(), UUID.randomUUID(),
            OffsetDateTime.now().minusDays(1), 30, "Consultation"
        );

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> service.bookForPatient(request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(doctorRepository, patientRepository, appointmentRepository);
    }

    @Test
    void scheduleRejectsEndBeforeStart() {
        var from = java.time.Instant.now();
        var to = from.minusSeconds(60);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> service.getDoctorSchedule(UUID.randomUUID(), from, to)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(doctorRepository, appointmentRepository);
    }
}
