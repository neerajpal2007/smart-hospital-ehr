package com.hospital.patient.service;

import com.hospital.patient.dto.PatientCreateRequest;
import com.hospital.patient.entity.Patient;
import com.hospital.patient.enums.Gender;
import com.hospital.patient.repository.PatientRepository;
import com.hospital.user.entity.User;
import com.hospital.user.enums.Role;
import com.hospital.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {
    @Mock PatientRepository patientRepository;
    @Mock UserRepository userRepository;
    @InjectMocks PatientService service;

    @Test
    void createRejectsNonPatientAccount() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setRole(Role.DOCTOR);
        when(userRepository.findByUsername("doctor1")).thenReturn(Optional.of(user));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> service.createForCurrentUser(request(), "doctor1")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(patientRepository, never()).save(any());
    }

    @Test
    void createRejectsSecondProfileForSameAccount() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setRole(Role.PATIENT);
        when(userRepository.findByUsername("patient1")).thenReturn(Optional.of(user));
        when(patientRepository.existsByUser_Id(user.getId())).thenReturn(true);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> service.createForCurrentUser(request(), "patient1")
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(patientRepository, never()).save(any());
    }

    @Test
    void createGeneratesMedicalRecordNumber() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("patient1");
        user.setEmail("patient1@example.com");
        user.setRole(Role.PATIENT);
        when(userRepository.findByUsername("patient1")).thenReturn(Optional.of(user));
        when(patientRepository.existsByUser_Id(user.getId())).thenReturn(false);
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.createForCurrentUser(request(), "patient1");

        assertTrue(response.medicalRecordNumber().matches("PAT-[0-9A-F-]{36}"));
        assertEquals("Asha", response.firstName());
    }

    private PatientCreateRequest request() {
        return new PatientCreateRequest(
            null, "Asha", "Sharma", LocalDate.of(2000, 1, 2),
            Gender.FEMALE, "9876543210", "Jabalpur", null, null
        );
    }
}
