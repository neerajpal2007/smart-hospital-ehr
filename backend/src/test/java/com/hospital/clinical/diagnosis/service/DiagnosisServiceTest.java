package com.hospital.clinical.diagnosis.service;
import com.hospital.clinical.diagnosis.repository.DiagnosisRepository;
import com.hospital.encounter.repository.EncounterRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class DiagnosisServiceTest {
 @Mock DiagnosisRepository diagnosisRepository; @Mock EncounterRepository encounterRepository;
 @InjectMocks DiagnosisService service;
 @Test void unknownEncounterCannotLoadDiagnoses() {
  UUID id=UUID.randomUUID(); when(encounterRepository.existsById(id)).thenReturn(false);
  ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.getByEncounter(id));
  assertEquals(HttpStatus.NOT_FOUND,ex.getStatusCode()); verifyNoInteractions(diagnosisRepository);
 }
}