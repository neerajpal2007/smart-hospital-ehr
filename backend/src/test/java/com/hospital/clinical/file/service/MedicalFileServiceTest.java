package com.hospital.clinical.file.service;
import com.hospital.clinical.file.repository.MedicalFileRepository;
import com.hospital.patient.repository.PatientRepository;
import com.hospital.encounter.repository.EncounterRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class MedicalFileServiceTest {
 @Mock MedicalFileRepository fileRepository; @Mock PatientRepository patientRepository;
 @Mock EncounterRepository encounterRepository; @Mock MinioStorageService storage;
 @InjectMocks MedicalFileService service;
 @Test void uploadRequiresPatientProfile() {
  when(patientRepository.findByUser_Username("missing")).thenReturn(Optional.empty());
  ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.uploadForSelf(
   new MockMultipartFile("file","a.pdf","application/pdf",new byte[]{1}),null,null,"missing"));
  assertEquals(HttpStatus.NOT_FOUND,ex.getStatusCode()); verifyNoInteractions(storage,fileRepository);
 }
}