package com.hospital.encounter.service;

import com.hospital.encounter.dto.EncounterCreateRequest;
import com.hospital.encounter.enums.EncounterType;
import com.hospital.encounter.repository.EncounterRepository;
import com.hospital.doctor.repository.DoctorRepository;
import com.hospital.patient.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EncounterServiceTest {
    @Mock EncounterRepository encounterRepository;
    @Mock PatientRepository patientRepository;
    @Mock DoctorRepository doctorRepository;
    @InjectMocks EncounterService service;

    @Test
    void createReturnsNotFoundForUnknownPatient() {
        var request = new EncounterCreateRequest(
            UUID.randomUUID(), EncounterType.OUTPATIENT, "Fever"
        );
        when(patientRepository.findById(request.patientId())).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> service.create(request, "doctor1")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(doctorRepository, encounterRepository);
    }
}
