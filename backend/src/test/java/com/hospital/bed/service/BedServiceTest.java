package com.hospital.bed.service;
import com.hospital.bed.repository.BedRepository;
import com.hospital.bed.enums.BedStatus;
import com.hospital.ward.repository.WardRepository;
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
class BedServiceTest {
 @Mock BedRepository bedRepository; @Mock WardRepository wardRepository;
 @InjectMocks BedService service;
 @Test void unknownBedReturnsNotFound() {
  UUID id=UUID.randomUUID(); when(bedRepository.findByIdForUpdate(id)).thenReturn(Optional.empty());
  ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.updateStatus(id,BedStatus.MAINTENANCE));
  assertEquals(HttpStatus.NOT_FOUND,ex.getStatusCode());
 }
}