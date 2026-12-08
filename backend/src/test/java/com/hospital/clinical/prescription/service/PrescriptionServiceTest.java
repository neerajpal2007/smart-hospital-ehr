package com.hospital.clinical.prescription.service;
import com.hospital.clinical.prescription.repository.PrescriptionRepository;
import com.hospital.encounter.repository.EncounterRepository;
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
class PrescriptionServiceTest {
 @Mock PrescriptionRepository prescriptionRepository; @Mock EncounterRepository encounterRepository;
 @InjectMocks PrescriptionService service;
 @Test void unknownEncounterReturnsNotFound() {
  UUID id=UUID.randomUUID(); when(encounterRepository.findById(id)).thenReturn(Optional.empty());
  ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.getForEncounter(id,"doctor"));
  assertEquals(HttpStatus.NOT_FOUND,ex.getStatusCode()); verifyNoInteractions(prescriptionRepository);
 }
}