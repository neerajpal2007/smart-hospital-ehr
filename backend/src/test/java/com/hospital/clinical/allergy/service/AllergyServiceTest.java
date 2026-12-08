package com.hospital.clinical.allergy.service;
import com.hospital.clinical.allergy.repository.PatientAllergyRepository;
import com.hospital.patient.repository.PatientRepository;
import com.hospital.encounter.repository.EncounterRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class AllergyServiceTest {
 @Mock PatientAllergyRepository allergyRepository; @Mock PatientRepository patientRepository;
 @Mock EncounterRepository encounterRepository; @InjectMocks AllergyService service;
 @Test void patientWithNoAllergiesGetsEmptyList() {
  UUID id=UUID.randomUUID(); when(allergyRepository.findAllByPatient_IdOrderByCreatedAtDesc(id)).thenReturn(List.of());
  assertTrue(service.getForPatient(id).isEmpty());
 }
}