package com.hospital.department.service;
import com.hospital.department.repository.DepartmentRepository;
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
class DepartmentServiceTest {
 @Mock DepartmentRepository repository;
 @InjectMocks DepartmentService service;
 @Test void unknownDepartmentReturnsNotFound() {
  UUID id=UUID.randomUUID(); when(repository.findById(id)).thenReturn(Optional.empty());
  ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.getById(id));
  assertEquals(HttpStatus.NOT_FOUND,ex.getStatusCode());
 }
}