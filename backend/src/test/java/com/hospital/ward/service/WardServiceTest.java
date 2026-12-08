package com.hospital.ward.service;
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
class WardServiceTest {
 @Mock WardRepository repository; @InjectMocks WardService service;
 @Test void unknownWardReturnsNotFound() {
  UUID id=UUID.randomUUID(); when(repository.findById(id)).thenReturn(Optional.empty());
  ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.getById(id));
  assertEquals(HttpStatus.NOT_FOUND,ex.getStatusCode());
 }
}