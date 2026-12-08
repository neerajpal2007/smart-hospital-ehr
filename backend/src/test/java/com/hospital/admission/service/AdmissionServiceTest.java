package com.hospital.admission.service;

import com.hospital.admission.dto.AdmissionCreateRequest;
import com.hospital.admission.repository.AdmissionRepository;
import com.hospital.bed.repository.BedRepository;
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
class AdmissionServiceTest {
    @Mock AdmissionRepository admissionRepository;
    @Mock BedRepository bedRepository;
    @Mock PatientRepository patientRepository;
    @Mock DoctorRepository doctorRepository;
    @InjectMocks AdmissionService service;

    @Test
    void admitReturnsNotFoundWhenBedDoesNotExist() {
        var request = new AdmissionCreateRequest(
            UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
            "Emergency admission", "Initial assessment"
        );
        when(bedRepository.findByIdForUpdate(request.bedId())).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> service.admit(request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(patientRepository, doctorRepository);
    }
}
